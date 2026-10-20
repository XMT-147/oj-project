package com.oj.system.domain.sysuser.dto;

import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/18 15:22
 *
 *
 * DTO (Data Transfer Object)：主要用来接数据。前端 -> 后端
 */
@Data
public class LoginDTO {         //把账号、密码两个参数打包成一个对象，用于接收登录请求参数。
    private String userAccount;
    private String password;
}

