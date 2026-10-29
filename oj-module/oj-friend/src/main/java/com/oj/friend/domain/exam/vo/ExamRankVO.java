package com.oj.friend.domain.exam.vo;

import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/28 16:59
 */
@Data
public class ExamRankVO {
    private Long userId;

    private String nickName;

    private int examRank;

    private int score;
}

