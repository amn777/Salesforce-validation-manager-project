package com.sfdc.validationmanager.controller;

import com.sfdc.validationmanager.dto.ApiResponse;
import com.sfdc.validationmanager.dto.DeployResultDto;
import com.sfdc.validationmanager.dto.ToggleRequestDto;
import com.sfdc.validationmanager.dto.ValidationRuleDto;
import com.sfdc.validationmanager.service.ValidationRuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/rules")
@RequiredArgsConstructor
public class ValidationRuleController {

    private final ValidationRuleService validationRuleService;

    /**
     * GET /api/rules
     * Fetch all Account validation rules.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ValidationRuleDto>>> getAllRules() {
        log.info("GET /api/rules - fetching all validation rules");
        List<ValidationRuleDto> rules = validationRuleService.getAllRules();
        return ResponseEntity.ok(ApiResponse.success(rules,
                "Fetched " + rules.size() + " validation rule(s)"));
    }

    /**
     * PUT /api/rules/{id}/enable
     * Enable a single validation rule.
     */
    @PutMapping("/{id}/enable")
    public ResponseEntity<ApiResponse<ValidationRuleDto>> enableRule(@PathVariable String id) {
        log.info("PUT /api/rules/{}/enable", id);
        ValidationRuleDto updated = validationRuleService.enableRule(id);
        return ResponseEntity.ok(ApiResponse.success(updated, "Rule enabled successfully"));
    }

    /**
     * PUT /api/rules/{id}/disable
     * Disable a single validation rule.
     */
    @PutMapping("/{id}/disable")
    public ResponseEntity<ApiResponse<ValidationRuleDto>> disableRule(@PathVariable String id) {
        log.info("PUT /api/rules/{}/disable", id);
        ValidationRuleDto updated = validationRuleService.disableRule(id);
        return ResponseEntity.ok(ApiResponse.success(updated, "Rule disabled successfully"));
    }

    /**
     * PUT /api/rules/toggle-all
     * Toggle all rules to the same active state.
     * Body: { "active": true | false }
     */
    @PutMapping("/toggle-all")
    public ResponseEntity<ApiResponse<List<ValidationRuleDto>>> toggleAll(
            @RequestBody ToggleRequestDto request) {
        log.info("PUT /api/rules/toggle-all - active={}", request.getActive());
        List<ValidationRuleDto> rules = validationRuleService.toggleAllRules(
                Boolean.TRUE.equals(request.getActive()));
        return ResponseEntity.ok(ApiResponse.success(rules,
                "All rules set to active=" + request.getActive()));
    }

    /**
     * PUT /api/rules/toggle-batch
     * Toggle a batch of specific rules.
     * Body: { "ruleIds": ["id1", "id2"], "active": true | false }
     */
    @PutMapping("/toggle-batch")
    public ResponseEntity<ApiResponse<List<ValidationRuleDto>>> toggleBatch(
            @RequestBody ToggleRequestDto request) {
        log.info("PUT /api/rules/toggle-batch - {} rules, active={}", 
                request.getRuleIds() != null ? request.getRuleIds().size() : 0, 
                request.getActive());
        List<ValidationRuleDto> rules = validationRuleService.toggleMultipleRules(
                request.getRuleIds(), Boolean.TRUE.equals(request.getActive()));
        return ResponseEntity.ok(ApiResponse.success(rules,
                "Toggled " + (request.getRuleIds() != null ? request.getRuleIds().size() : 0) + " rules"));
    }

    /**
     * POST /api/rules/deploy
     * Deploy current rule states to Salesforce via Metadata API.
     * Body (optional): list of rules to deploy; if empty, deploys all current rules.
     */
    @PostMapping("/deploy")
    public ResponseEntity<ApiResponse<DeployResultDto>> deployRules(
            @RequestBody(required = false) List<ValidationRuleDto> rules) {
        log.info("POST /api/rules/deploy");
        DeployResultDto result = validationRuleService.deployRules(rules);
        return ResponseEntity.ok(ApiResponse.success(result,
                result.isSuccess() ? "Deployment successful" : "Deployment failed"));
    }
}
