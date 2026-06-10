package com.sfdc.validationmanager.exception;

public class SalesforceAuthException extends RuntimeException {

    public SalesforceAuthException(String message) {
        super(message);
    }

    public SalesforceAuthException(String message, Throwable cause) {
        super(message, cause);
    }
}
