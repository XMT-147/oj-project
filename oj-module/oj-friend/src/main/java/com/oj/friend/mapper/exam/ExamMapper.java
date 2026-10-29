package com.oj.friend.mapper.exam;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.oj.friend.domain.exam.Exam;
import com.oj.friend.domain.exam.dto.ExamQueryDTO;
import com.oj.friend.domain.exam.vo.ExamVO;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/27 23:51
 */
public interface ExamMapper extends BaseMapper<Exam> {
    List<ExamVO> selectExamList(ExamQueryDTO examQueryDTO);
}

