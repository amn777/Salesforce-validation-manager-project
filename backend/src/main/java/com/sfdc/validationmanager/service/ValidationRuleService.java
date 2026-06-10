package com.sfdc.validationmanager.service;

import com.sfdc.validationmanager.dto.DeployResultDto;
import com.sfdc.validationmanager.dto.ValidationRuleDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ValidationRuleService {

    private final SalesforceToolingService toolingService;
    private final SalesforceMetadataService metadataService;

    /**
     * Fetch all validation rules for the Account object.
     */
    public List<ValidationRuleDto> getAllRules() {
        return toolingService.fetchValidationRules();
    }

    /**
     * Enable a single validation rule.
     */
    public ValidationRuleDto enableRule(String ruleId) {
        log.info("Enabling rule: {}", ruleId);
        toolingService.updateValidationRule(ruleId, true);
        ValidationRuleDto updated = toolingService.fetchValidationRuleById(ruleId);
        updated.setActive(true);
        return updated;
    }

    /**
     * Disable a single validation rule.
     */
    public ValidationRuleDto disableRule(String ruleId) {
        log.info("Disabling rule: {}", ruleId);
        toolingService.updateValidationRule(ruleId, false);
        ValidationRuleDto updated = toolingService.fetchValidationRuleById(ruleId);
        updated.setActive(false);
        return updated;
    }

    /**
     * Toggle all rules to the given active state.
     */
    public List<ValidationRuleDto> toggleAllRules(boolean active) {
        log.info("Toggling all rules to active={}", active);
        List<ValidationRuleDto> allRules = toolingService.fetchValidationRules();
        for (ValidationRuleDto rule : allRules) {
            toolingService.updateValidationRule(rule.getId(), active);
        }
        // Re-fetch to get confirmed state
        return toolingService.fetchValidationRules();
    }

    /**
     * Toggle a batch of rules to given active state.
     */
    public List<ValidationRuleDto> toggleMultipleRules(List<String> ruleIds, boolean active) {
        log.info("Toggling {} rules to active={}", ruleIds.size(), active);
        for (String ruleId : ruleIds) {
            toolingService.updateValidationRule(ruleId, active);
        }
        return toolingService.fetchValidationRules();
    }

    /**
     * Deploy all rules using Metadata API.
     */
    public DeployResultDto deployRules(List<ValidationRuleDto> rules) {
        int requestedRuleCount = rules == null ? 0 : rules.size();
        log.info("Deploying {} requested rule(s) via Metadata API", requestedRuleCount);
        if (rules == null || rules.isEmpty()) {
            // Deploy current state of all rules
            List<ValidationRuleDto> currentRules = toolingService.fetchValidationRules();
            return metadataService.deployValidationRules(currentRules);
        }
        return metadataService.deployValidationRules(rules);
    }
}

