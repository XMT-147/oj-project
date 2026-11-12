package com.oj.friend.service.exam;

import com.oj.common.core.domain.TableDataInfo;
import com.oj.friend.domain.exam.dto.ExamQueryDTO;
import com.oj.friend.domain.exam.dto.ExamRankDTO;
import com.oj.friend.domain.exam.vo.ExamVO;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/27 23:46
 */
public interface IExamService {
    List<ExamVO> list(ExamQueryDTO examQueryDTO);

    TableDataInfo redisList(ExamQueryDTO examQueryDTO);

    String getFirstQuestion(Long examId);

    String preQuesiton(Long examId,Long questionId);

    String nextQuestion(Long examId,Long questionId);

    TableDataInfo rankList(ExamRankDTO examRankDTO);

}

