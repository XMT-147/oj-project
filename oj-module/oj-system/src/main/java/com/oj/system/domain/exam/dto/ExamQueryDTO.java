package com.oj.system.domain.exam.dto;

import com.oj.common.core.domain.PageQueryDTO;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/14 16:51
 */
@Data
public class ExamQueryDTO extends PageQueryDTO {
    private String title;

    private String startTime;

    private String endTime;
}

