package com.oj.system.service.question;

import com.oj.common.core.domain.TableDataInfo;
import com.oj.system.domain.question.dto.QuestionAddDTO;
import com.oj.system.domain.question.dto.QuestionEditDTO;
import com.oj.system.domain.question.dto.QuestionQueryDTO;
import com.oj.system.domain.question.vo.QuestionDetailVO;
import com.oj.system.domain.question.vo.QuestionVO;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/10 20:20
 */
public interface IQuestionService {
    List<QuestionVO> list(QuestionQueryDTO questionQueryDTO);

    boolean add(QuestionAddDTO questionAddDTO);

    QuestionDetailVO detail(Long questionId);

    int edit(QuestionEditDTO questionEditDTO);

    int delete(Long questionId);
}

