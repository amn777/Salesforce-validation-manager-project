package com.sfdc.validationmanager.service;

import com.sfdc.validationmanager.config.SalesforceOAuthProperties;
import com.sfdc.validationmanager.dto.OAuthTokenResponse;
import com.sfdc.validationmanager.exception.SalesforceAuthException;
import com.sfdc.validationmanager.security.TokenStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class OAuthService {

    private final SalesforceOAuthProperties oauthProperties;
    private final TokenStore tokenStore;
    private final WebClient.Builder webClientBuilder;

    /**
     * Build the Salesforce OAuth authorization URL to redirect the user.
     */
    public String buildAuthorizationUrl(String state) {
        return oauthProperties.getAuthUrl()
                + "?response_type=code"
                + "&client_id=" + oauthProperties.getClientId()
                + "&redirect_uri=" + encodeUrl(oauthProperties.getRedirectUri())
                + "&scope=" + encodeUrl(oauthProperties.getScopes())
                + (state != null ? "&state=" + state : "");
    }

    /**
     * Exchange authorization code for access + refresh tokens.
     */
    public OAuthTokenResponse exchangeCodeForTokens(String code) {
        log.info("Exchanging authorization code for tokens");

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "authorization_code");
        formData.add("client_id", oauthProperties.getClientId());
        formData.add("client_secret", oauthProperties.getClientSecret());
        formData.add("redirect_uri", oauthProperties.getRedirectUri());
        formData.add("code", code);

        try {
            OAuthTokenResponse response = webClientBuilder.build()
                    .post()
                    .uri(oauthProperties.getTokenUrl())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(formData))
                    .retrieve()
                    .onStatus(status -> status.isError(), clientResponse ->
                            clientResponse.bodyToMono(String.class).map(body ->
                                    new SalesforceAuthException("Token exchange failed: " + body)))
                    .bodyToMono(OAuthTokenResponse.class)
                    .block();

            if (response == null || response.getAccessToken() == null) {
                throw new SalesforceAuthException("Received empty token response from Salesforce");
            }

            // Store tokens in session
            storeTokens(response);
            log.info("Successfully obtained tokens for instance: {}", response.getInstanceUrl());

            return response;

        } catch (SalesforceAuthException e) {
            throw e;
        } catch (Exception e) {
            throw new SalesforceAuthException("Failed to exchange authorization code: " + e.getMessage(), e);
        }
    }

    /**
     * Refresh the access token using the stored refresh token.
     */
    public void refreshAccessToken() {
        if (tokenStore.getRefreshToken() == null) {
            throw new SalesforceAuthException("No refresh token available. Please re-authenticate.");
        }

        log.info("Refreshing access token");

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "refresh_token");
        formData.add("client_id", oauthProperties.getClientId());
        formData.add("client_secret", oauthProperties.getClientSecret());
        formData.add("refresh_token", tokenStore.getRefreshToken());

        try {
            OAuthTokenResponse response = webClientBuilder.build()
                    .post()
                    .uri(oauthProperties.getTokenUrl())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(formData))
                    .retrieve()
                    .onStatus(status -> status.isError(), clientResponse ->
                            clientResponse.bodyToMono(String.class).map(body ->
                                    new SalesforceAuthException("Token refresh failed: " + body)))
                    .bodyToMono(OAuthTokenResponse.class)
                    .block();

            if (response == null || response.getAccessToken() == null) {
                throw new SalesforceAuthException("Received empty refresh response from Salesforce");
            }

            storeTokens(response);
            log.info("Successfully refreshed access token");

        } catch (SalesforceAuthException e) {
            throw e;
        } catch (Exception e) {
            throw new SalesforceAuthException("Failed to refresh token: " + e.getMessage(), e);
        }
    }

    /**
     * Revoke the current session's tokens.
     */
    public void revokeTokens() {
        if (tokenStore.getAccessToken() != null) {
            try {
                webClientBuilder.build()
                        .post()
                        .uri(tokenStore.getInstanceUrl() + "/services/oauth2/revoke")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .body(BodyInserters.fromFormData("token", tokenStore.getAccessToken()))
                        .retrieve()
                        .toBodilessEntity()
                        .block();
                log.info("Successfully revoked tokens");
            } catch (Exception e) {
                log.warn("Error revoking tokens (proceeding with local clear): {}", e.getMessage());
            }
        }
        tokenStore.clear();
    }

    /**
     * Get the valid access token, refreshing if needed.
     */
    public String getValidAccessToken() {
        if (!tokenStore.isAuthenticated()) {
            throw new IllegalStateException("Not authenticated. Please login with Salesforce.");
        }
        if (tokenStore.isExpired()) {
            refreshAccessToken();
        }
        return tokenStore.getAccessToken();
    }

    private void storeTokens(OAuthTokenResponse response) {
        tokenStore.setAccessToken(response.getAccessToken());
        tokenStore.setRefreshToken(response.getRefreshToken());
        tokenStore.setInstanceUrl(response.getInstanceUrl());
        tokenStore.setTokenType(response.getTokenType());
        // Tokens typically expire in 2 hours; set conservative 1h55m
        tokenStore.setExpiresAt(Instant.now().plusSeconds(6900));

        // Extract user/org ID from identity URL: https://login.salesforce.com/id/{orgId}/{userId}
        if (response.getId() != null) {
            String[] parts = response.getId().split("/");
            if (parts.length >= 2) {
                tokenStore.setUserId(parts[parts.length - 1]);
                tokenStore.setOrgId(parts[parts.length - 2]);
            }
        }
    }

    private String encodeUrl(String value) {
        try {
            return java.net.URLEncoder.encode(value, "UTF-8");
        } catch (Exception e) {
            return value;
        }
    }
}
