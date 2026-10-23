package com.oj.system.mapper.exam;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oj.system.domain.exam.Exam;
import com.oj.system.domain.exam.dto.ExamQueryDTO;
import com.oj.system.domain.exam.vo.ExamVO;
import com.oj.system.domain.question.Question;
import com.oj.system.domain.question.dto.QuestionQueryDTO;
import com.oj.system.domain.question.vo.QuestionVO;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/14 17:00
 */
public interface ExamMapper extends BaseMapper<Exam> {
    List<ExamVO> selectExamList(ExamQueryDTO examQueryDTO);

}

