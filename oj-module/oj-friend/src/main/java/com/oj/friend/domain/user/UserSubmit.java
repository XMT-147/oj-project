package com.oj.friend.domain.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/28 17:01
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("tb_user_submit")
public class UserSubmit {
    @TableId(value = "SUBMIT_ID", type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long submitId;

    private Long userId; //唯一确定用户     2001/2002

    private Long questionId;  //唯一确定题目  100      100     102

    private Long examId;   //唯一确定竞赛      1       2          3   4    null

    private Integer programType;

    private String userCode;

    private Integer pass;

    private Integer score;

    private String exeMessage;

    private String caseJudgeRes;
}

