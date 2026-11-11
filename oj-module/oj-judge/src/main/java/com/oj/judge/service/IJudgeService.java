package com.oj.judge.service;

import com.oj.api.domain.dto.JudgeSubmitDTO;
import com.oj.api.domain.vo.UserQuestionResultVO;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/9 11:42
 */
public interface IJudgeService {
    UserQuestionResultVO doJudgeJavaCode(JudgeSubmitDTO judgeSubmitDTO);
}

