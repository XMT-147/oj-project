package com.oj.friend.domain.question.vo;

import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/4 20:47
 */
@Data
public class QuestionDetailVO extends QuestionVO {

    private Long timeLimit;

    private Long spaceLimit;

    private String content;

    private String defaultCode;
}

