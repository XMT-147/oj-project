package com.oj.friend.domain.exam.dto;

import com.oj.common.core.domain.PageQueryDTO;
import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/27 23:50
 */
@Data
public class ExamQueryDTO extends PageQueryDTO {
    private String title;

    private String startTime;

    private String endTime;

    private Integer type; //0未完赛  , 1历史竞赛
}

