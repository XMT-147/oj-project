package com.oj.system.domain.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.oj.common.core.domain.BaseEntity;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/23 22:08
 */
@Data
@TableName("tb_user")
public class User extends BaseEntity {
    /**
     * 用户id（主键）
     */
    @TableId(type = IdType.ASSIGN_ID) // 如果用雪花算法生成ID用这个，如果是数据库自增用 IdType.AUTO
    private Long userId;

    /**
     * 用户昵称
     */
    private String nickName;

    /**
     * 用户头像
     */
    private String headImage;

    /**
     * 用户状态 1: 男  2：女
     */
    private Integer sex;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 验证码
     */
    private String code;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 微信号
     */
    private String wechat;

    /**
     * 学校
     */
    private String schoolName;

    /**
     * 专业
     */
    private String majorName;

    /**
     * 个人介绍
     */
    private String introduce;

    /**
     * 用户状态 0: 拉黑  1：正常
     */
    private Integer status;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新人
     */
    private Long updateBy;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

