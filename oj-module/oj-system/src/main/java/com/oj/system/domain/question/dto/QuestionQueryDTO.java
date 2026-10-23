package com.oj.system.domain.question.dto;

import com.oj.common.core.domain.PageQueryDTO;
import lombok.Data;

import java.util.Set;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/10 20:01
 */
@Data
public class QuestionQueryDTO extends PageQueryDTO {
    private String title;

    private Integer difficulty;

    private String excludeIdStr;

    private Set<Long> excludeIdSet;



}

