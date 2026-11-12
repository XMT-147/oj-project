package com.oj.job.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.oj.job.domain.user.UserExam;
import com.oj.job.domain.user.UserScore;

import java.util.List;


/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/28 17:05
 */
public interface UserExamMapper extends BaseMapper<UserExam> {
  void updateUserScoreAndRank(List<UserScore> userScoreList);
}

