package com.oj.system.controller;

import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/17 16:18
 */
@Data
public class LoginResult {

    private int code; //0 失败 , 1 成功
    private String msg;  //发送的信息
}

