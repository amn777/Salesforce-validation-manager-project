package com.sfdc.validationmanager.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sfdc.validationmanager.config.SalesforceApiProperties;
import com.sfdc.validationmanager.dto.ValidationRuleDto;
import com.sfdc.validationmanager.exception.SalesforceApiException;
import com.sfdc.validationmanager.security.TokenStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SalesforceToolingService {

    private final WebClient.Builder webClientBuilder;
    private final TokenStore tokenStore;
    private final OAuthService oauthService;
    private final SalesforceApiProperties apiProperties;
    private final ObjectMapper objectMapper;

    private static final String VALIDATION_RULES_QUERY = "SELECT Id, ValidationName, Active, Description, ErrorMessage, "
            +
            "EntityDefinition.QualifiedApiName, CreatedDate, LastModifiedDate " +
            "FROM ValidationRule " +
            "WHERE EntityDefinition.QualifiedApiName='Account'";

    /**
     * Fetch all validation rules from the Account object using Tooling API SOQL.
     */
    public List<ValidationRuleDto> fetchValidationRules() {
        String accessToken = oauthService.getValidAccessToken();
        String baseUrl = tokenStore.getInstanceUrl();

        log.info("Fetching validation rules from Salesforce Tooling API");

        String toolingQueryUrl = baseUrl + apiProperties.getToolingBasePath() + "/query/";

        try {
            String responseBody = webClientBuilder.build()
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme(extractScheme(toolingQueryUrl))
                            .host(extractHost(toolingQueryUrl))
                            .path(extractPath(toolingQueryUrl))
                            .queryParam("q", VALIDATION_RULES_QUERY)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(),
                            clientResponse -> clientResponse.bodyToMono(String.class)
                                    .map(body -> new SalesforceApiException("Tooling API client error: " + body,
                                            clientResponse.statusCode().value())))
                    .onStatus(status -> status.is5xxServerError(),
                            clientResponse -> clientResponse.bodyToMono(String.class)
                                    .map(body -> new SalesforceApiException("Tooling API server error: " + body)))
                    .bodyToMono(String.class)
                    .block();

            return parseValidationRulesResponse(responseBody);

        } catch (SalesforceApiException e) {
            throw e;
        } catch (Exception e) {
            throw new SalesforceApiException("Failed to fetch validation rules: " + e.getMessage(), e);
        }
    }

    /**
     * Update a single validation rule's active status via Tooling API PATCH.
     */
    public void updateValidationRule(String ruleId, boolean active) {
        String accessToken = oauthService.getValidAccessToken();
        String baseUrl = tokenStore.getInstanceUrl();

        log.info("Updating validation rule {} to active={}", ruleId, active);

        String updateUrl = baseUrl + apiProperties.getToolingBasePath() + "/sobjects/ValidationRule/" + ruleId;

        JsonNode existingRule = fetchValidationRuleNode(ruleId);
        Map<String, Object> payload = new HashMap<>();
        payload.put("FullName", existingRule.path("FullName").asText(existingRule.path("ValidationName").asText()));
        payload.put("Metadata", buildUpdatedMetadata(existingRule.path("Metadata"), active));

        try {
            webClientBuilder.build()
                    .patch()
                    .uri(updateUrl)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(payload)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(),
                            clientResponse -> clientResponse.bodyToMono(String.class)
                                    .map(body -> new SalesforceApiException("Update failed: " + body,
                                            clientResponse.statusCode().value())))
                    .onStatus(status -> status.is5xxServerError(),
                            clientResponse -> clientResponse.bodyToMono(String.class)
                                    .map(body -> new SalesforceApiException("Server error during update: " + body)))
                    .toBodilessEntity()
                    .block();

            log.info("Successfully updated validation rule {}", ruleId);

        } catch (SalesforceApiException e) {
            throw e;
        } catch (Exception e) {
            throw new SalesforceApiException("Failed to update validation rule: " + e.getMessage(), e);
        }
    }

    /**
     * Fetch a single validation rule by ID.
     */
    public ValidationRuleDto fetchValidationRuleById(String ruleId) {
        String accessToken = oauthService.getValidAccessToken();
        String baseUrl = tokenStore.getInstanceUrl();

        String url = baseUrl + apiProperties.getToolingBasePath() + "/sobjects/ValidationRule/" + ruleId;

        try {
            JsonNode node = fetchValidationRuleNode(ruleId);
            return mapNodeToDto(node);

        } catch (SalesforceApiException e) {
            throw e;
        } catch (Exception e) {
            throw new SalesforceApiException("Failed to fetch rule " + ruleId + ": " + e.getMessage(), e);
        }
    }

    private JsonNode fetchValidationRuleNode(String ruleId) {
        String accessToken = oauthService.getValidAccessToken();
        String baseUrl = tokenStore.getInstanceUrl();
        String url = baseUrl + apiProperties.getToolingBasePath() + "/sobjects/ValidationRule/" + ruleId;

        try {
            String responseBody = webClientBuilder.build()
                    .get()
                    .uri(url)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(),
                            clientResponse -> clientResponse.bodyToMono(String.class)
                                    .map(body -> new SalesforceApiException("Failed to read rule metadata: " + body,
                                            clientResponse.statusCode().value())))
                    .onStatus(status -> status.is5xxServerError(),
                            clientResponse -> clientResponse.bodyToMono(String.class).map(
                                    body -> new SalesforceApiException("Server error reading rule metadata: " + body)))
                    .bodyToMono(String.class)
                    .block();
            return objectMapper.readTree(responseBody);
        } catch (SalesforceApiException e) {
            throw e;
        } catch (Exception e) {
            throw new SalesforceApiException("Failed to fetch rule metadata " + ruleId + ": " + e.getMessage(), e);
        }
    }

    private Map<String, Object> buildUpdatedMetadata(JsonNode metadataNode, boolean active) {
        if (metadataNode == null || metadataNode.isMissingNode() || metadataNode.isNull()) {
            throw new SalesforceApiException("Salesforce did not return Metadata for this validation rule.");
        }
        Map<String, Object> metadata = objectMapper.convertValue(metadataNode, Map.class);
        metadata.put("active", active);
        metadata.values().removeIf(value -> value == null);
        return metadata;
    }

    private List<ValidationRuleDto> parseValidationRulesResponse(String responseBody) {
        List<ValidationRuleDto> rules = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode records = root.path("records");

            if (records.isArray()) {
                for (JsonNode record : records) {
                    ValidationRuleDto dto = mapRecordToDto(record);
                    rules.add(dto);
                }
            }
        } catch (Exception e) {
            throw new SalesforceApiException("Failed to parse validation rules response: " + e.getMessage(), e);
        }
        log.info("Fetched {} validation rules", rules.size());
        return rules;
    }

    private ValidationRuleDto mapRecordToDto(JsonNode record) {
        String objectName = "Account";
        JsonNode entityDef = record.path("EntityDefinition");
        if (!entityDef.isMissingNode() && !entityDef.isNull()) {
            objectName = entityDef.path("QualifiedApiName").asText("Account");
        }

        return ValidationRuleDto.builder()
                .id(record.path("Id").asText())
                .validationName(record.path("ValidationName").asText())
                .apiName(record.path("ValidationName").asText())
                .active(record.path("Active").asBoolean(false))
                .objectName(objectName)
                .description(record.path("Description").asText(""))
                .errorMessage(record.path("ErrorMessage").asText(""))
                .errorConditionFormula(record.path("ErrorConditionFormula").asText(""))
                .createdDate(record.path("CreatedDate").asText(""))
                .lastModifiedDate(record.path("LastModifiedDate").asText(""))
                .build();
    }

    private ValidationRuleDto mapNodeToDto(JsonNode node) {
        return ValidationRuleDto.builder()
                .id(node.path("Id").asText())
                .validationName(node.path("ValidationName").asText())
                .apiName(node.path("ValidationName").asText())
                .active(node.path("Active").asBoolean(false))
                .objectName("Account")
                .build();
    }

    // URL parsing helpers
    private String extractScheme(String url) {
        return url.startsWith("https") ? "https" : "http";
    }

    private String extractHost(String url) {
        String noScheme = url.replaceFirst("https?://", "");
        int slashIdx = noScheme.indexOf('/');
        return slashIdx >= 0 ? noScheme.substring(0, slashIdx) : noScheme;
    }

    private String extractPath(String url) {
        String noScheme = url.replaceFirst("https?://", "");
        int slashIdx = noScheme.indexOf('/');
        return slashIdx >= 0 ? noScheme.substring(slashIdx) : "/";
    }
}
