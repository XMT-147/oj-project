package com.oj.friend.domain.question.dto;

import com.oj.common.core.domain.PageQueryDTO;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/2 11:13
 */
@Data
public class QuestionQueryDTO extends PageQueryDTO {


    private String keyword;


    private Integer difficulty;



}

