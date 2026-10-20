package com.oj.system.domain.sysuser.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/18 16:09
 *
 *
 *
 * DTO (Data Transfer Object)：主要用来接数据。前端 -> 后端
 */



@Data
//参数合法性
public class SysUserSaveDTO {
    @Schema(description = "用户账号")
    @NotBlank(message = "用户账号不能为空")
    private String userAccount;
    @Schema(description = "用户密码")
    @NotBlank(message = "用户密码不能为空")
    private String password;

}

