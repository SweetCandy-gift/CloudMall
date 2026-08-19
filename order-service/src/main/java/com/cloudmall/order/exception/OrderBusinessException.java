package com.cloudmall.order.exception;

import org.springframework.http.HttpStatus;

/**
 * 订单服务可预期的业务异常。
 */
public class OrderBusinessException extends RuntimeException {

    private final HttpStatus status;

    public OrderBusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
