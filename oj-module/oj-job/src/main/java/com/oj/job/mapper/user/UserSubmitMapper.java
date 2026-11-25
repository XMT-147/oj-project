package com.oj.job.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oj.job.domain.user.UserScore;
import com.oj.job.domain.user.UserSubmit;

import java.util.List;
import java.util.Set;


/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/27 23:51
 */
public interface UserSubmitMapper extends BaseMapper<UserSubmit> {

    List<UserScore> selectUserScoreList(Set<Long> examIdSet);

    List<Long> selectHotQuestionList();
}



