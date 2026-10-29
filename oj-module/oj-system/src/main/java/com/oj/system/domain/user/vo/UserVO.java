package com.oj.system.domain.user.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/23 22:26
 */
@Data
public class UserVO {
    /**
     * 用户ID（表格第一列）
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    /**
     * 用户昵称（表格第二列）
     */
    private String nickName;

    /**
     * 用户性别（表格第三列，注意看页面上显示的是“男/女”而不是数字1/2，可以在后端转好，或者前端用字典转换）
     * 如果后端转：可以用 String 类型；如果前端转：用 Integer 类型（1男 2女）
     */
    private Integer sex;

    /**
     * 手机号（表格第四列）
     */
    private String phone;

    /**
     * 邮箱（表格第五列）
     */
    private String email;

    /**
     * 微信号（表格第六列）
     */
    private String wechat;

    /**
     * 学校（表格第七列，前端把学校和专业分两行显示了，所以我们需要分别传给他）
     */
    private String schoolName;

    /**
     * 专业（表格第七列）
     */
    private String majorName;

    /**
     * 个人介绍（表格第八列）
     */
    private String introduce;

    /**
     * 用户状态（表格第九列：正常/拉黑。通常数据库存的是 1/0，前端根据这个数字渲染不同颜色的标签）
     */
    private Integer status;
}

