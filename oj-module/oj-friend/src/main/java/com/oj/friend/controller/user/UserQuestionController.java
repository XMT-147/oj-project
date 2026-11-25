package com.oj.friend.controller.user;

import com.oj.api.domain.vo.UserQuestionResultVO;
import com.oj.common.core.controller.BaseController;
import com.oj.common.core.domain.R;
import com.oj.common.core.domain.TableDataInfo;
import com.oj.friend.domain.question.dto.QuestionQueryDTO;
import com.oj.friend.domain.user.dto.UserSubmitDTO;

import com.oj.friend.service.user.IUserQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/6 23:14
 */
@RestController
@RequestMapping("/user/question")
public class UserQuestionController extends BaseController {


    @Autowired
    private IUserQuestionService userQuestionService;
    //用户代码提交
    @PostMapping("/submit")
    public R<UserQuestionResultVO> submit(@RequestBody UserSubmitDTO submitDTO){
return userQuestionService.submit(submitDTO);
    }

    //用户代码提交
    @PostMapping("/rabbit/submit")
    public R<Void> rabbitSubmit(@RequestBody UserSubmitDTO submitDTO){
        return toR(userQuestionService.rabbitSubmit(submitDTO));
    }

    //获取判题结果
    @GetMapping("/exe/result")
    public R<UserQuestionResultVO> exeResult(Long examId,Long questionId,String currentTime){
        return R.ok(userQuestionService.exeResult(examId,questionId,currentTime));
    }


}

