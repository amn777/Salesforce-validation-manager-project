package com.sfdc.validationmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthStatusDto {

    private boolean authenticated;
    private String instanceUrl;
    private String userId;
    private String orgId;
    private String message;
}
