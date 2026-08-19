package com.cloudmall.product.exception;

import org.springframework.http.HttpStatus;

/**
 * 商品服务可预期的业务异常。
 */
public class ProductBusinessException extends RuntimeException {

    private final HttpStatus status;

    public ProductBusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
