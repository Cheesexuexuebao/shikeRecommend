package com.meituan.recommend.common.exception;

import com.meituan.recommend.common.result.Result;
import com.meituan.recommend.common.result.ResultCode;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<Object> handleBusinessException(BusinessException exception) {
        return new Result<Object>(exception.getCode(), exception.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Object> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldError() == null
                ? ResultCode.PARAM_ERROR.getMessage()
                : exception.getBindingResult().getFieldError().getDefaultMessage();
        return new Result<Object>(ResultCode.PARAM_ERROR.getCode(), message, null);
    }

    @ExceptionHandler(BindException.class)
    public Result<Object> handleBindException(BindException exception) {
        String message = exception.getBindingResult().getFieldError() == null
                ? ResultCode.PARAM_ERROR.getMessage()
                : exception.getBindingResult().getFieldError().getDefaultMessage();
        return new Result<Object>(ResultCode.PARAM_ERROR.getCode(), message, null);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Object> handleConstraintViolationException(ConstraintViolationException exception) {
        return new Result<Object>(ResultCode.PARAM_ERROR.getCode(), exception.getMessage(), null);
    }

    @ExceptionHandler(Exception.class)
    public Result<Object> handleException(Exception exception) {
        return new Result<Object>(ResultCode.FAILED.getCode(), exception.getMessage(), null);
    }
}
