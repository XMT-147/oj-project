package com.oj.friend.domain.user.dto;

import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/28 17:02
 */
@Data
public class UserUpdateDTO {
    private String headImage;

    private String nickName;

    private Integer sex;

    private String schoolName;

    private String majorName;

    private String phone;

    private String email;

    private String wechat;

    private String introduce;
}

