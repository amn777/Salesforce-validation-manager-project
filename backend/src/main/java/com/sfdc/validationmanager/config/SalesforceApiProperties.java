package com.sfdc.validationmanager.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "salesforce.api")
public class SalesforceApiProperties {

    private String version;
    private String toolingPath;
    private String metadataPath;

    public String getToolingBasePath() {
        return toolingPath.replace("{version}", version);
    }
}
