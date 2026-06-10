package com.sfdc.validationmanager.controller;

import com.sfdc.validationmanager.dto.ApiResponse;
import com.sfdc.validationmanager.dto.AuthStatusDto;
import com.sfdc.validationmanager.dto.OAuthTokenResponse;
import com.sfdc.validationmanager.security.TokenStore;
import com.sfdc.validationmanager.service.OAuthService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/oauth")
@RequiredArgsConstructor
public class OAuthController {

    private final OAuthService oauthService;
    private final TokenStore tokenStore;

    @Value("${frontend.url}")
    private String frontendUrl;

    /**
     * Step 1: Redirect user to Salesforce login page.
     * GET /oauth/authorize
     */
    @GetMapping("/authorize")
    public void authorize(HttpServletResponse response) throws IOException {
        String state = UUID.randomUUID().toString();
        String authUrl = oauthService.buildAuthorizationUrl(state);
        log.info("Redirecting to Salesforce OAuth: {}", authUrl);
        response.sendRedirect(authUrl);
    }

    /**
     * Step 2 & 3: Receive authorization code from Salesforce and exchange for tokens.
     * GET /oauth/callback?code=...&state=...
     */
    @GetMapping("/callback")
    public void callback(
            @RequestParam("code") String code,
            @RequestParam(value = "state", required = false) String state,
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "error_description", required = false) String errorDescription,
            HttpServletResponse response) throws IOException {

        if (error != null) {
            log.error("OAuth error: {} - {}", error, errorDescription);
            response.sendRedirect(frontendUrl + "?auth_error=" + error);
            return;
        }

        try {
            OAuthTokenResponse tokenResponse = oauthService.exchangeCodeForTokens(code);
            log.info("OAuth callback successful, redirecting to frontend");
            response.sendRedirect(frontendUrl + "?auth_success=true");
        } catch (Exception e) {
            log.error("Failed to exchange code for tokens: {}", e.getMessage());
            response.sendRedirect(frontendUrl + "?auth_error=token_exchange_failed");
        }
    }

    /**
     * Check current authentication status.
     * GET /oauth/status
     */
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<AuthStatusDto>> status() {
        AuthStatusDto statusDto = AuthStatusDto.builder()
                .authenticated(tokenStore.isAuthenticated())
                .instanceUrl(tokenStore.getInstanceUrl())
                .userId(tokenStore.getUserId())
                .orgId(tokenStore.getOrgId())
                .message(tokenStore.isAuthenticated() ? "Authenticated" : "Not authenticated")
                .build();

        return ResponseEntity.ok(ApiResponse.success(statusDto, "Auth status retrieved"));
    }

    /**
     * Logout and revoke tokens.
     * POST /oauth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        oauthService.revokeTokens();
        return ResponseEntity.ok(ApiResponse.success(null, "Logged out successfully"));
    }
}
