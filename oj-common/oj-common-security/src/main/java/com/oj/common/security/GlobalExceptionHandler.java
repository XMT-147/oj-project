package com.oj.common.security;

import com.oj.common.core.domain.R;
import com.oj.common.core.enums.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/21 8:57
 */
    /**
     * 全局异常处理器
     */

    @RestControllerAdvice
    @Slf4j
    public class GlobalExceptionHandler    //这里可以额外加一下报警机制,能让程序员快速处理报错
    {
        /**
         * 请求⽅式不⽀持
         */
        @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
        public R<?> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e,
                                                        HttpServletRequest request)
        {
            String requestURI = request.getRequestURI();
        log.error("请求地址'{}',不⽀持'{}'请求", requestURI, e.getMethod());
            return R.fail(ResultCode.ERROR);
        }

        /**
         * 拦截运⾏时异常
         */
        @ExceptionHandler(RuntimeException.class)
        public R<?> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
            String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发⽣运行时异常.", requestURI, e);
            return R.fail(ResultCode.ERROR);
        }

        /**
         * 系统异常
         */
        @ExceptionHandler(Exception.class)
        public R<?> handleException(Exception e, HttpServletRequest request) {
            String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发⽣异常.", requestURI, e);
            return R.fail(ResultCode.ERROR);
        }
    }


