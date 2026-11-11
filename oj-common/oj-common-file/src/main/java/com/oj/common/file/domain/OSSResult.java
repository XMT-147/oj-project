package com.oj.common.file.domain;

import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/4 16:19
 */
@Data
public class OSSResult {
    private String name;

    /**
     * 对象状态：true成功，false失败
     */
    private boolean success;
}

