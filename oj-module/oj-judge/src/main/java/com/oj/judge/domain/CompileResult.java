package com.oj.judge.domain;

import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/9 11:52
 */
@Data
public class CompileResult {

    private boolean compiled;  //编译是否成功

    private String exeMessage;  //编译输出信息 （错误信息）
}

