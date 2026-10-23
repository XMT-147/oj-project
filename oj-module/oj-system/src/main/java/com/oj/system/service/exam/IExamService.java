package com.oj.system.service.exam;

import com.oj.system.domain.exam.dto.ExamAddDTO;
import com.oj.system.domain.exam.dto.ExamEditDTO;
import com.oj.system.domain.exam.dto.ExamQueryDTO;
import com.oj.system.domain.exam.dto.ExamQuestAddDTO;
import com.oj.system.domain.exam.vo.ExamDetailVO;
import com.oj.system.domain.exam.vo.ExamVO;

import java.util.List;

public interface IExamService {
    List<ExamVO> list(ExamQueryDTO examQueryDTO);

    String add(ExamAddDTO examAddDTO);

    boolean questionAdd(ExamQuestAddDTO examQuestAddDTO);

    ExamDetailVO detail(Long examId);

    int edit(ExamEditDTO examEditDTO);

    int questionDelete(Long examId, Long questionId);

    int delete(Long examId);

    int publish(Long examId);

    int cancelPublish(Long examId);
}
