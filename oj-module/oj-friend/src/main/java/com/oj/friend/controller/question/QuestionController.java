package com.oj.friend.controller.question;

import com.oj.common.core.controller.BaseController;
import com.oj.common.core.domain.R;
import com.oj.common.core.domain.TableDataInfo;
import com.oj.friend.domain.question.dto.QuestionQueryDTO;
import com.oj.friend.domain.question.vo.QuestionDetailVO;
import com.oj.friend.domain.question.vo.QuestionVO;
import com.oj.friend.service.question.IQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/2 11:11
 */
@RestController
@RequestMapping("/question")
public class QuestionController extends BaseController {

    @Autowired
    private IQuestionService questionService;

    @GetMapping("/semiLogin/list")
    public TableDataInfo list(QuestionQueryDTO questionQueryDTO){
        return questionService.list(questionQueryDTO);
    }


    //热榜
    @GetMapping("/semiLogin/hotList")
    public R<List<QuestionVO>> hotList() {
        return R.ok(questionService.hotList());
    }


    @GetMapping("/detail")
    public R<QuestionDetailVO> detail(Long questionId){
        return R.ok(questionService.detail(questionId));
    }

    //知道题目的顺序列表  , 当提前题目是哪个(questionId))
    //redis list数据类型   key: q:l   value: quesitonId
    //上一题
    @GetMapping("/preQuestion")
    public R<String> preQuestion(Long questionId){  //由于Long型的quesitonId是由雪花算法生成的,可能会截断,这里将Long换成String
        return R.ok(questionService.preQuesiton(questionId));
    }
    //下一题
    @GetMapping("/nextQuestion")
    public R<String> nextQuestion(Long questionId){
        return R.ok(questionService.nextQuesiton(questionId));
    }

}

