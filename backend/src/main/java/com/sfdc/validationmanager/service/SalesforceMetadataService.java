package com.sfdc.validationmanager.service;

import com.sfdc.validationmanager.config.SalesforceApiProperties;
import com.sfdc.validationmanager.dto.DeployResultDto;
import com.sfdc.validationmanager.dto.ValidationRuleDto;
import com.sfdc.validationmanager.exception.SalesforceApiException;
import com.sfdc.validationmanager.security.TokenStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class SalesforceMetadataService {

    private final WebClient.Builder webClientBuilder;
    private final TokenStore tokenStore;
    private final OAuthService oauthService;
    private final SalesforceApiProperties apiProperties;

    /**
     * Deploy validation rule changes using Metadata API (REST deploy endpoint).
     */
    public DeployResultDto deployValidationRules(List<ValidationRuleDto> rules) {
        String accessToken = oauthService.getValidAccessToken();
        String baseUrl = tokenStore.getInstanceUrl();

        log.info("Deploying {} validation rules via Metadata API", rules.size());

        try {
            // Build ZIP package with Account object metadata
            byte[] zipBytes = buildDeploymentPackage(rules);
            String base64Zip = Base64.getEncoder().encodeToString(zipBytes);

            // Build SOAP deploy request
            String soapBody = buildDeployRequest(base64Zip);

            String metadataUrl = baseUrl + "/services/Soap/m/" + apiProperties.getVersion().replace("v", "");

            String responseBody = webClientBuilder.build()
                    .post()
                    .uri(metadataUrl)
                    .header(HttpHeaders.CONTENT_TYPE, "text/xml; charset=UTF-8")
                    .header("SOAPAction", "\"\"")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .bodyValue(soapBody)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(), clientResponse ->
                            clientResponse.bodyToMono(String.class).map(body ->
                                    new SalesforceApiException("Metadata deploy failed: " + body)))
                    .onStatus(status -> status.is5xxServerError(), clientResponse ->
                            clientResponse.bodyToMono(String.class).map(body ->
                                    new SalesforceApiException("Server error during deploy: " + body)))
                    .bodyToMono(String.class)
                    .block();

            return parseDeployResponse(responseBody, rules.size());

        } catch (SalesforceApiException e) {
            throw e;
        } catch (Exception e) {
            throw new SalesforceApiException("Failed to deploy validation rules: " + e.getMessage(), e);
        }
    }

    /**
     * Build the ZIP package containing the validation rule metadata XML.
     * Uses the object-level metadata approach (Account.object) to toggle individual rules.
     */
    private byte[] buildDeploymentPackage(List<ValidationRuleDto> rules) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {

            // package.xml
            String packageXml = buildPackageXml();
            addZipEntry(zos, "package.xml", packageXml);

            // Account.object metadata (contains all validation rules)
            String accountObjectXml = buildAccountObjectXml(rules);
            addZipEntry(zos, "objects/Account.object", accountObjectXml);
        }
        return baos.toByteArray();
    }

    private String buildPackageXml() {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <Package xmlns="http://soap.sforce.com/2006/04/metadata">
                    <types>
                        <members>Account</members>
                        <name>CustomObject</name>
                    </types>
                    <version>%s</version>
                </Package>
                """.formatted(apiProperties.getVersion().replace("v", ""));
    }

    private String buildAccountObjectXml(List<ValidationRuleDto> rules) {
        StringBuilder rulesXml = new StringBuilder();
        for (ValidationRuleDto rule : rules) {
            rulesXml.append("""
                    <validationRules>
                        <fullName>%s</fullName>
                        <active>%s</active>
                        <description>%s</description>
                        <errorConditionFormula>%s</errorConditionFormula>
                        <errorMessage>%s</errorMessage>
                    </validationRules>
                    """.formatted(
                    escapeXml(rule.getApiName()),
                    rule.isActive(),
                    escapeXml(rule.getDescription() != null ? rule.getDescription() : ""),
                    escapeXml(rule.getErrorConditionFormula() != null ? rule.getErrorConditionFormula() : "true"),
                    escapeXml(rule.getErrorMessage() != null ? rule.getErrorMessage() : "Validation failed")
            ));
        }

        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <CustomObject xmlns="http://soap.sforce.com/2006/04/metadata">
                %s
                </CustomObject>
                """.formatted(rulesXml.toString());
    }

    private String buildDeployRequest(String base64Zip) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                                  xmlns:met="http://soap.sforce.com/2006/04/metadata">
                    <soapenv:Body>
                        <met:deploy>
                            <met:ZipFile>%s</met:ZipFile>
                            <met:DeployOptions>
                                <met:allowMissingFiles>false</met:allowMissingFiles>
                                <met:autoUpdatePackage>false</met:autoUpdatePackage>
                                <met:checkOnly>false</met:checkOnly>
                                <met:ignoreWarnings>true</met:ignoreWarnings>
                                <met:performRetrieve>false</met:performRetrieve>
                                <met:purgeOnDelete>false</met:purgeOnDelete>
                                <met:rollbackOnError>true</met:rollbackOnError>
                                <met:runTests></met:runTests>
                                <met:singlePackage>true</met:singlePackage>
                                <met:testLevel>NoTestRun</met:testLevel>
                            </met:DeployOptions>
                        </met:deploy>
                    </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(base64Zip);
    }

    private DeployResultDto parseDeployResponse(String responseBody, int ruleCount) {
        // Parse deployment ID from SOAP response
        String deploymentId = extractXmlValue(responseBody, "id");
        boolean success = !responseBody.contains("<success>false</success>")
                && !responseBody.contains("<faultstring>");

        String status = success ? "Succeeded" : "Failed";
        String message = success
                ? "Successfully deployed " + ruleCount + " validation rule(s) to Salesforce"
                : "Deployment encountered errors. Check Salesforce deployment status.";

        if (!success && responseBody.contains("<faultstring>")) {
            String fault = extractXmlValue(responseBody, "faultstring");
            message = "Deployment failed: " + fault;
        }

        return DeployResultDto.builder()
                .success(success)
                .deploymentId(deploymentId != null ? deploymentId : UUID.randomUUID().toString())
                .status(status)
                .message(message)
                .rulesDeployed(success ? ruleCount : 0)
                .build();
    }

    private void addZipEntry(ZipOutputStream zos, String name, String content) throws Exception {
        ZipEntry entry = new ZipEntry(name);
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        entry.setSize(bytes.length);
        zos.putNextEntry(entry);
        zos.write(bytes);
        zos.closeEntry();
    }

    private String extractXmlValue(String xml, String tag) {
        String open = "<" + tag + ">";
        String close = "</" + tag + ">";
        int start = xml.indexOf(open);
        int end = xml.indexOf(close);
        if (start >= 0 && end > start) {
            return xml.substring(start + open.length(), end);
        }
        return null;
    }

    private String escapeXml(String value) {
        if (value == null) return "";
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
