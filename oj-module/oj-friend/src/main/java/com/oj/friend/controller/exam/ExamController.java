package com.oj.friend.controller.exam;

import com.oj.common.core.controller.BaseController;
import com.oj.common.core.domain.TableDataInfo;
import com.oj.friend.domain.exam.dto.ExamQueryDTO;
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

}

