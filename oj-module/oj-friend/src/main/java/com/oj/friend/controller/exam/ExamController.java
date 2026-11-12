package com.oj.friend.controller.exam;

import com.oj.common.core.controller.BaseController;
import com.oj.common.core.domain.R;
import com.oj.common.core.domain.TableDataInfo;
import com.oj.friend.domain.exam.dto.ExamQueryDTO;
import com.oj.friend.domain.exam.dto.ExamRankDTO;
import com.oj.friend.service.exam.IExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/27 23:30
 */
@RestController
@RequestMapping("/exam")
public class ExamController extends BaseController {

    @Autowired
    private IExamService examService;

    @GetMapping("/semiLogin/list")   //semeLogin统一url给游客(即未登录也能访问的接口),semeLogin可在网关统一配置
    public TableDataInfo list(ExamQueryDTO examQueryDTO){
        return getTableDatainfo(examService.list(examQueryDTO));
    }

    //优化
    @GetMapping("/semiLogin/redis/list")   //将特定数据存到redis中,
    public TableDataInfo redisList(ExamQueryDTO examQueryDTO){
        return examService.redisList(examQueryDTO);
    }


    //竞赛排名
    @GetMapping("/rank/list")   //将特定数据存到redis中,
    public TableDataInfo rankList(ExamRankDTO examRankDTO){
        return examService.rankList(examRankDTO);
    }

    @GetMapping("/getFirstQuestion")
    public R<String> getFirstQuestion(Long examId){
        //逻辑:获取竞赛中题目的顺序列表, 将排在第一个的题目返回给前端
        //redis list数据类型   key: e:q:l:examId   value: quesitonId
        return R.ok(examService.getFirstQuestion(examId));

    }

    //知道题目的顺序列表  , 当提前题目是哪个(questionId))
    //redis list数据类型   key: q:l   value: quesitonId
    //上一题
    @GetMapping("/preQuestion")
    public R<String> preQuestion(Long examId,Long questionId){  //由于Long型的quesitonId是由雪花算法生成的,可能会截断,这里将Long换成String
        return R.ok(examService.preQuesiton(examId,questionId));
    }
    //下一题
    @GetMapping("/nextQuestion")
    public R<String> nextQuestion(Long examId,Long questionId){
        return R.ok(examService.nextQuestion(examId,questionId));
    }


}

