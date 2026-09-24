package com.oj.common.core.domain;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/17 11:45
 */
@Data
public class BaseEntity {
    private Long createBy;

    private LocalDateTime createTime;

    private Long updateBy;

    private LocalDateTime updateTime;
}

