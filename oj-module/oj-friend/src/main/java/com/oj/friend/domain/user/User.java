package com.oj.friend.domain.user;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.oj.common.core.domain.BaseEntity;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/23 22:08
 */
@Data
@TableName("tb_user")
public class User extends BaseEntity {

    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(value = "USER_ID", type = IdType.ASSIGN_ID)// 如果用雪花算法生成ID用这个，如果是数据库自增用 IdType.AUTO
    private Long userId;

    private String nickName;

    private String headImage;

    private Integer sex;

    private String phone;

    private String code;

    private String email;

    private String wechat;

    private String schoolName;

    private String majorName;

    private String introduce;

    private Integer status;
}

