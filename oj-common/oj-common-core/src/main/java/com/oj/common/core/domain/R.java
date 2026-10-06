package com.oj.common.core.domain;

import com.oj.common.core.enums.ResultCode;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/18 14:40
 */
@Data
public class R<T>{    //泛型


    private int code;     //定义一些固定的code,前后端统一: 0 1 2 3分别对应什么意思,

    private String msg;   //通常是code的说明,一个code对应一个msg

    private T data;   //请求某个接口返回的数据,如list ,SysUser等,  用<<泛型>>去来应对不同接口返回的不同数据




    //前后端统一响应结果封装类,规范后端所有接口返回给前端的数据格式
    public static <T> R<T> ok() {
        return assembleResult(null, ResultCode.SUCCESS);
    }

    public static <T> R<T> ok(T data) {
        return assembleResult(data, ResultCode.SUCCESS);
    }

    public static <T> R<T> fail() {
        return assembleResult(null, ResultCode.FAILED);
    }
    public static <T> R<T> fail(int code, String msg) {
        return assembleResult(code,msg,null);
    }

    /**
     * 指定错误码
     *
     * @param resultCode 指定错误码
     * @param <T>
     * @return
     */
    public static <T> R<T> fail(ResultCode resultCode) {
        return assembleResult(null, resultCode);
    }

    private static <T> R<T> assembleResult(T data, ResultCode resultCode) {
        R<T> r = new R<>();
        r.setCode(resultCode.getCode());
        r.setData(data);
        r.setMsg(resultCode.getMsg());
        return r;
    }

    private static <T> R<T> assembleResult(int code,String msg,T data) {
        R<T> r = new R<>();
        r.setCode(code);
        r.setData(data);
        r.setMsg(msg);
        return r;
    }
}

