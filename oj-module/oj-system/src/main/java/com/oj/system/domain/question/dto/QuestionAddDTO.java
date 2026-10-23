package com.oj.system.domain.question.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/13 10:37
 */
@Data
public class QuestionAddDTO {
    @NotBlank(message = "题目标题不能为空")
    private String title;

    @NotNull(message = "难度不能为空")
    @Min(value = 1, message = "难度只能是 1、2、3")
    @Max(value = 3, message = "难度只能是 1、2、3")
    private Integer difficulty;

    @NotNull(message = "时间限制不能为空")
    private Long timeLimit;

    @NotNull(message = "空间限制不能为空")
    private Long spaceLimit;

    @NotBlank(message = "题目内容不能为空")
    private String content;

    @NotBlank(message = "题目用例不能为空")
    private String questionCase;

    @NotBlank(message = "默认代码块不能为空")
    private String defaultCode;  //默认代码块

    @NotBlank(message = "main 函数不能为空")
    private String mainFuc;   //main函数
}

