package com.oj.judge.controller;

import com.oj.api.domain.dto.JudgeSubmitDTO;
import com.oj.api.domain.vo.UserQuestionResultVO;
import com.oj.common.core.domain.R;
import com.oj.judge.service.IJudgeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/9 11:35
 */
@RestController
@RequestMapping("/judge")
public class JudgeController {
    @Autowired
    private IJudgeService judgeService;



    @PostMapping("/doJudgeJavaCode")
    public R<UserQuestionResultVO> doJudgeJavaCode(@RequestBody JudgeSubmitDTO judgeSubmitDTO){
        return R.ok(judgeService.doJudgeJavaCode(judgeSubmitDTO));
    }
}


