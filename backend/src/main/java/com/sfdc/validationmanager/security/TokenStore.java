package com.sfdc.validationmanager.security;

import lombok.Data;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.time.Instant;

@Data
@Component
@SessionScope
public class TokenStore implements Serializable {

    private String accessToken;
    private String refreshToken;
    private String instanceUrl;
    private String tokenType;
    private Instant expiresAt;
    private String userId;
    private String orgId;

    public boolean isAuthenticated() {
        return accessToken != null && !accessToken.isBlank();
    }

    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }

    public void clear() {
        this.accessToken = null;
        this.refreshToken = null;
        this.instanceUrl = null;
        this.tokenType = null;
        this.expiresAt = null;
        this.userId = null;
        this.orgId = null;
    }
}
