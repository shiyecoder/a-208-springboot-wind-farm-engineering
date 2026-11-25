package com.windpower.common;

/**
 * 自定义业务异常类
 */
public class BusinessException extends RuntimeException {

    /** 错误码 */
    private int code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
