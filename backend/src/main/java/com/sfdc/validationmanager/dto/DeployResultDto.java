package com.sfdc.validationmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeployResultDto {

    private boolean success;
    private String deploymentId;
    private String status;
    private String message;
    private List<String> errors;
    private int rulesDeployed;
}
