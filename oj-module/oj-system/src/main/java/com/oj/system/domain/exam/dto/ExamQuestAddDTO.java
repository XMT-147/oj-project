package com.oj.system.domain.exam.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.LinkedHashSet;


/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/19 11:42
 */
@Data
public class ExamQuestAddDTO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long examId;//竞赛id

    private LinkedHashSet<Long> questionIdSet;//竞赛中的题目id  ,用set而不是list是set的特点是去重,而用LinkedHashSet则是保证有序

}

