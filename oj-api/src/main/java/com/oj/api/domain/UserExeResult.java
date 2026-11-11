package com.oj.api.domain;

import lombok.Data;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/9 10:23
 */
@Data
public class UserExeResult {
    private String input;

    private String output;   //期望输出

    private String exeOutput; //实际输出
}

