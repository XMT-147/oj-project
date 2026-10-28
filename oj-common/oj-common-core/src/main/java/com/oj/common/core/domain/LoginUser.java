package com.oj.common.core.domain;

import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/27 16:41
 */
@Data
public class LoginUser {

    private String nickName;  //用户昵称
    private Integer identity; //1.表示普通用户   2,表示管理用户
    private String headImage;//头像
}

