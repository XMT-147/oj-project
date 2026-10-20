package com.oj.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.oj.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/16 22:48
 */
@Data
@TableName("tb_sys_user")

public class SysUser extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)    //来自Mybatis-plus 的雪花算法来实现自增id功能
    private Long userId;         //主键  不使用自增id,用雪花算法

    private String userAccount;

    private String password;

    private String nickName;



}

