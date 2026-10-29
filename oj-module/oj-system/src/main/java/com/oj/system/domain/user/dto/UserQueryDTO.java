package com.oj.system.domain.user.dto;

import com.oj.common.core.domain.PageQueryDTO;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/23 22:18
 */
@Data
public class UserQueryDTO extends PageQueryDTO {

    /**
     * 用户ID(搜索框)
     */
    private Long userId;

    /**
     * 用户昵称(搜索框)
     */
    private String nickName;


}

