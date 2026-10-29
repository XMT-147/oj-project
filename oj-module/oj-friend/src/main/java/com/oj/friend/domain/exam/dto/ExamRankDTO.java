package com.oj.friend.domain.exam.dto;

import com.oj.common.core.domain.PageQueryDTO;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/28 16:59
 */
@Data
public class ExamRankDTO extends PageQueryDTO {
    private Long examId;
}

