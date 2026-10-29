package com.oj.friend.domain.user.dto;

import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/28 17:01
 */
@Data
public class UserSubmitDTO {
    private Long examId;  //可选

    private Long questionId;

    private Integer programType;  // (0: java  1:cpp 2: golang)

    private String userCode;
}

