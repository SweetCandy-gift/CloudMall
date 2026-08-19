package com.cloudmall.user.web;

import com.cloudmall.user.exception.UserBusinessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 将用户业务异常和参数校验异常转换为稳定的 HTTP 响应。
 */
@RestControllerAdvice
public class UserExceptionHandler {

    @ExceptionHandler(UserBusinessException.class)
    public ResponseEntity<ApiError> handleBusinessException(UserBusinessException exception) {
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
