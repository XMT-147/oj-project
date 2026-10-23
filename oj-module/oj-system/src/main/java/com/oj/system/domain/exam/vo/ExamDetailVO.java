package com.oj.system.domain.exam.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.oj.system.domain.question.vo.QuestionVO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/21 11:42
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExamDetailVO {
    private String title;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    private List<QuestionVO> examQuestionList;
}

