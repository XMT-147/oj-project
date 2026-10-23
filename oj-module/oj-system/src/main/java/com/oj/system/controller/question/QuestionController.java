package com.oj.system.controller.question;

import com.oj.common.core.controller.BaseController;
import com.oj.common.core.domain.R;
import com.oj.common.core.domain.TableDataInfo;
import com.oj.system.domain.question.dto.QuestionAddDTO;
import com.oj.system.domain.question.dto.QuestionEditDTO;
import com.oj.system.domain.question.dto.QuestionQueryDTO;
import com.oj.system.domain.question.vo.QuestionDetailVO;
import com.oj.system.service.question.IQuestionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/10 19:51
 */
@RestController
@RequestMapping("/question")
@Tag(name="题目管理接口")

public class QuestionController extends BaseController {

    @Autowired
    private IQuestionService questionService;
    @GetMapping("/list")
    public TableDataInfo list(QuestionQueryDTO questionQueryDTO){

        return getTableDatainfo(questionService.list(questionQueryDTO));
    }

       //@RequestBody 的核心作用就一句话：告诉 Spring Boot，把前端发来的 JSON 字符串，自动“变”成你方法里的 Java 对象
       @PostMapping("/add")
    public R<Void> add(@RequestBody QuestionAddDTO questionAddDTO){
           return toR(questionService.add(questionAddDTO));

    }

    @GetMapping("/detail")
    public R<QuestionDetailVO> detail(Long questionId){
        System.out.println("收到 id = " + questionId);
        return R.ok(questionService.detail(questionId));
    }

    @PutMapping("/edit")
    public R<Void> edit(@RequestBody QuestionEditDTO questionEditDTO){
        return toR(questionService.edit(questionEditDTO));
    }

    @DeleteMapping("/delete")
    public R<Void> delete(Long questionId){
        return toR(questionService.delete(questionId));
    }



}

