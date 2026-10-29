package com.oj.common.core.enums;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/27 16:04
 */
public enum UserStatus {
    Normal(1),
    Block(0)
    ;

    private Integer value;
    UserStatus(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}

