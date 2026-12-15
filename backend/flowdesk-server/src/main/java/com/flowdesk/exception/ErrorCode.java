package com.flowdesk.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    BAD_REQUEST(40001, "请求参数错误"),
    UNAUTHORIZED(40100, "未登录"),
    FORBIDDEN(40300, "没有操作权限"),
    NOT_FOUND(40400, "资源不存在"),
    CONFLICT(40900, "数据冲突"),
    INTERNAL_ERROR(50000, "服务器内部错误");

    private final Integer code;
    private final String message;
}
