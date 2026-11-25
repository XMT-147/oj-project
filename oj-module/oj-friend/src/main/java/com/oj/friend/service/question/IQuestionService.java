package com.oj.friend.service.question;


import com.oj.common.core.domain.TableDataInfo;
import com.oj.friend.domain.question.dto.QuestionQueryDTO;

import com.oj.friend.domain.question.vo.QuestionDetailVO;
import com.oj.friend.domain.question.vo.QuestionVO;

import java.util.List;


public interface IQuestionService {
    TableDataInfo list(QuestionQueryDTO questionQueryDTO);

    QuestionDetailVO detail(Long questionId);

    String preQuesiton(Long questionId);

    String nextQuesiton(Long questionId);


    List<QuestionVO> hotList();

}
