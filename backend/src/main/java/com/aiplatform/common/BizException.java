package com.aiplatform.common;

public class BizException extends RuntimeException {
    private final int code;

    public BizException(ErrorCode ec) {
        super(ec.message());
        this.code = ec.code();
    }

    public BizException(ErrorCode ec, String message) {
        super(message);
        this.code = ec.code();
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() { return code; }
}
