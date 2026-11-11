package com.oj.friend.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oj.friend.domain.user.UserSubmit;


/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/27 23:51
 */
public interface UserSubmitMapper extends BaseMapper<UserSubmit> {

    UserSubmit selectCurrentUserSubmit(Long userId, Long examId, Long questionId, String currentTime);
}

