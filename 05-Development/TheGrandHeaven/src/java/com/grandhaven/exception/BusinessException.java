package com.grandhaven.exception;

/**
 * Custom unchecked exception for business rule violations across modules.
 * 
 * Layer: Util/Exception
 * Module: 2
 * UC: UC06-UC10
 * BR: BR-03, BR-06, BR-09, Data BR #8, #11, #14
 * @author Phan Hải Minh
 */
public class BusinessException extends RuntimeException {

    private final String errorCode;
    private final int httpStatusCode;

    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatusCode = 400;
    }

    public BusinessException(String errorCode, String message, int httpStatusCode) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatusCode = httpStatusCode;
    }

    public BusinessException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatusCode = 500;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public int getHttpStatusCode() {
        return httpStatusCode;
    }
}
