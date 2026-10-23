package com.oj.common.security.exception;

import com.oj.common.core.enums.ResultCode;
import lombok.Data;
import lombok.Getter;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/3 19:18
 */
@Getter
public class ServiceException extends RuntimeException {
    private ResultCode resultCode;

    public ServiceException(ResultCode resultCode) {
        this.resultCode = resultCode;
    }
}

