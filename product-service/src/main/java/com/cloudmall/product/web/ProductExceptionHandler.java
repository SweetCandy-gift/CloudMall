package com.cloudmall.product.web;

import com.cloudmall.product.exception.ProductBusinessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 将商品业务异常和参数校验异常转换为稳定的 HTTP 响应。
 */
@RestControllerAdvice
public class ProductExceptionHandler {

    @ExceptionHandler(ProductBusinessException.class)
    public ResponseEntity<ApiError> handleBusinessException(ProductBusinessException exception) {
        return ResponseEntity.status(exception.getStatus())
                .body(new ApiError(exception.getStatus().value(), exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationException(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("请求参数不合法");
        return ResponseEntity.badRequest().body(new ApiError(400, message));
    }
}
