package com.flowdesk.exception;

import com.flowdesk.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    //全局拦截并返回BusinessException报错
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(
            BusinessException e){
        HttpStatus status = switch (e.getCode()){
            case 40001 -> HttpStatus.BAD_REQUEST;
            case 40400 -> HttpStatus.NOT_FOUND;
            case 40900 -> HttpStatus.CONFLICT;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };

        return ResponseEntity.status(status)
                .body(Result.error(e.getCode(), e.getMessage()));
    }

    //拦截请求参数的错误 当 @Valid 校验失败时
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValidation(
            MethodArgumentNotValidException e) {

        String message = e.getBindingResult()
                .getAllErrors()
                .getFirst()
                .getDefaultMessage();

        return ResponseEntity.badRequest()
                .body(Result.error(40001, message));
    }

    //拦截数据库唯一键异常
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Result<Void>> handleDuplicateKey(
            DuplicateKeyException e) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Result.error(40900, "数据已存在"));
    }

    //兜底异常处理
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(
            Exception e) {

        log.error("系统发生异常", e);

        return ResponseEntity.internalServerError()
                .body(Result.error(50000, "服务器内部错误"));
    }


}
