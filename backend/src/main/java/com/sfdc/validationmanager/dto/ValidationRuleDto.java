package com.sfdc.validationmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationRuleDto {

    private String id;
    private String validationName;
    private String apiName;
    private boolean active;
    private String objectName;
    private String description;
    private String errorMessage;
    private String errorConditionFormula;
    private String createdDate;
    private String lastModifiedDate;
}
