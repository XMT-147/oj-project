package com.oj.job.domain.user;

import lombok.Data;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/11 23:25
 */
@Data
public class UserScore {
    private Long examId;

    private Long userId;

    private int score;

    private int examRank;

}

