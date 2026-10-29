package com.oj.friend.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oj.friend.domain.exam.vo.ExamRankVO;
import com.oj.friend.domain.exam.vo.ExamVO;
import com.oj.friend.domain.user.User;
import com.oj.friend.domain.user.UserExam;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/28 17:05
 */
public interface UserExamMapper extends BaseMapper<UserExam> {
    List<ExamVO> selectUserExamList(Long userId);

    List<ExamRankVO> selectExamRankList(Long examId);
}

