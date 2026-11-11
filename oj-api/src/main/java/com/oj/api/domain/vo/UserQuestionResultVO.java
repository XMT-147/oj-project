package com.oj.api.domain.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.oj.api.domain.UserExeResult;
import lombok.Data;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/9 10:25
 */
@Data
public class UserQuestionResultVO {
    //是够通过标识
    private Integer pass; // 0  未通过  1 通过

    private String exeMessage; //异常信息

    private List<UserExeResult> userExeResultList;

    @JsonIgnore
    private Integer score;
}

