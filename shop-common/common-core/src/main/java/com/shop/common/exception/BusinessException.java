package com.shop.common.exception;

import lombok.Getter;

/**
 * 业务异常
 *
 * @author Shop-Demo
 * @date 2026-01-15
 */
@Getter
public class BusinessException extends RuntimeException {

    private Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
