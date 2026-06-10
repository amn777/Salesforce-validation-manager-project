package com.sfdc.validationmanager.exception;

public class SalesforceApiException extends RuntimeException {

    private final int statusCode;

    public SalesforceApiException(String message) {
        super(message);
        this.statusCode = 500;
    }

    public SalesforceApiException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public SalesforceApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 500;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
