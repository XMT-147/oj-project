package com.oj.friend.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.oj.friend.domain.user.UserSubmit;

import java.util.List;



/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/27 23:51
 */
public interface UserSubmitMapper extends BaseMapper<UserSubmit> {

    UserSubmit selectCurrentUserSubmit(Long userId, Long examId, Long questionId, String currentTime);


    /**
     * 统计今日每道题的提交独立用户数（查询 tb_user_submit）
     * @return 列表，包含 question_id、submitUserCount
     */
    List<Long> selectHotQuestionList();

}

