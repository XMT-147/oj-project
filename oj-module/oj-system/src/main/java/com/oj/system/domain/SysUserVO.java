package com.oj.system.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/18 18:00
 */
@Data
public class SysUserVO {
    @Schema(description = "用户账号")
    private String userAccount;
    @Schema(description = "用户昵称")
    private String nickName;
}

