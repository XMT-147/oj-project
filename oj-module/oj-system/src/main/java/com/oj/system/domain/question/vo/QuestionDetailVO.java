package com.oj.system.domain.question.vo;

import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/13 15:00
 */
@Data
public class QuestionDetailVO {
    private Long questionId;

    private String title;

    private Integer difficulty;

    private Long timeLimit;

    private Long spaceLimit;

    private String content;

    private String questionCase;

    private String defaultCode;

    private String mainFuc;
}

