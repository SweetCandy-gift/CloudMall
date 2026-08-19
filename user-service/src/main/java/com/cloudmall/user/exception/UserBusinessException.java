package com.cloudmall.user.exception;

import org.springframework.http.HttpStatus;

/**
 * 用户服务可预期的业务异常。
 */
public class UserBusinessException extends RuntimeException {

    private final HttpStatus status;

    public UserBusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
