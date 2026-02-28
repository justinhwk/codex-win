package com.pim.common.exception;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    SUCCESS(0, "成功"),
    SYSTEM_ERROR(500, "系统错误"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    DATA_EXISTS(1001, "数据已存在"),
    DATA_NOT_EXISTS(1002, "数据不存在"),
    USER_NOT_EXISTS(2001, "用户不存在"),
    PASSWORD_ERROR(2002, "密码错误"),
    USER_DISABLED(2003, "用户已禁用"),
    TOKEN_EXPIRED(3001, "Token已过期"),
    TOKEN_INVALID(3002, "Token无效");

    private final Integer code;
    private final String message;
}
