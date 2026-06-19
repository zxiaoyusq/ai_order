package com.aiplatform.common;

public enum ErrorCode {

    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "状态冲突"),
    INTERNAL(500, "服务器内部错误"),

    USERNAME_EXISTS(1001, "用户名已存在"),
    BAD_CREDENTIAL(1002, "用户名或密码错误"),
    USER_DISABLED(1003, "账号已被禁用"),
    ROLE_MISMATCH(1004, "角色不匹配"),

    DEVELOPER_NOT_AUDIT(2001, "工程师资料未通过审核"),
    SERVICE_NOT_AUDIT(2002, "服务包未通过审核"),
    DEMAND_NOT_AUDIT(2003, "需求未通过审核"),

    QUOTE_NOT_PENDING(3001, "报价不是待处理状态"),
    DEMAND_ALREADY_SELECTED(3002, "需求已选定其它报价"),

    ORDER_STATUS_INVALID(4001, "订单状态不允许此操作");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int code() { return code; }
    public String message() { return message; }
}
