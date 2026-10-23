package com.oj.system.service.question.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.oj.common.core.constants.Constants;
import com.oj.common.core.enums.ResultCode;
import com.oj.common.security.exception.ServiceException;
import com.oj.system.domain.question.Question;
import com.oj.system.domain.question.dto.QuestionAddDTO;
import com.oj.system.domain.question.dto.QuestionEditDTO;
import com.oj.system.domain.question.dto.QuestionQueryDTO;
import com.oj.system.domain.question.vo.QuestionDetailVO;
import com.oj.system.domain.question.vo.QuestionVO;
import com.oj.system.mapper.question.QuestionMapper;
import com.oj.system.service.question.IQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/10 20:21
 */
@Service
public class IQuestionServiceImpl implements IQuestionService {

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    public List<QuestionVO> list(QuestionQueryDTO questionQueryDTO) {
        //1.在列表显示中排除已经新增的题目
        String excludeIdStr = questionQueryDTO.getExcludeIdStr();
        if(StrUtil.isNotEmpty(excludeIdStr)){
            String[] excludeIdArr = excludeIdStr.split(Constants.SPLIT_SEM);
            //1.将String类型->Long类型
            //2.去重
            Set<Long> excludeIdSet = Arrays.stream(excludeIdArr)
                    .map(Long::valueOf)
                    .collect(Collectors.toSet());
            questionQueryDTO.setExcludeIdSet(excludeIdSet);
        }
        //2.分页
        PageHelper.startPage(questionQueryDTO.getPageNum(), questionQueryDTO.getPageSize());
        //3.查数据库返回数据
        return questionMapper.selectQuestionList(questionQueryDTO);


        //questionVOList==null || questionVOList.isEmpty()
//        if(CollectionUtil.isEmpty(questionVOList)){
//            return TableDataInfo.empty();
//        }
//        new PageInfo(questionVOList).getTotal();
//        return TableDataInfo.success(questionVOList, questionVOList.size());
//    }
    }

    @Override
    public int add(QuestionAddDTO questionAddDTO) {
        //新增题目前用title判断,数据库是否已有该题目,防止重复
        List<Question> questionList =questionMapper.selectList(new LambdaQueryWrapper<Question>()
                .eq(Question::getTitle, questionAddDTO.getTitle()));

        if(CollectionUtil.isNotEmpty(questionList)){
            throw new ServiceException(ResultCode.FAILED_ALREADY_EXISTS);
        }

        Question question = new Question();
        BeanUtil.copyProperties(questionAddDTO, question);
        return questionMapper.insert(question);

    }

    @Override
    public QuestionDetailVO detail(Long questionId) {
        /*数据库返回一条记录。
        把这条记录封装成 Question 对象，赋值给 question。
        此时 question = 一个装着 id=? 数据的 Entity 对象
        */

        Question question = getQuestionOrThrow(questionId);

        QuestionDetailVO questionDetailVO=new QuestionDetailVO();
        BeanUtil.copyProperties(question,questionDetailVO);
        return questionDetailVO;

    }

    @Override
    public int edit(QuestionEditDTO questionEditDTO) {

        Question oldQuestion = getQuestionOrThrow(questionEditDTO.getQuestionId());

        oldQuestion.setTitle(questionEditDTO.getTitle());
        oldQuestion.setDifficulty(questionEditDTO.getDifficulty());
        oldQuestion.setTimeLimit(questionEditDTO.getTimeLimit());
        oldQuestion.setSpaceLimit(questionEditDTO.getSpaceLimit());
        oldQuestion.setContent(questionEditDTO.getContent());
        oldQuestion.setQuestionCase(questionEditDTO.getQuestionCase());
        oldQuestion.setDefaultCode(questionEditDTO.getDefaultCode());
        oldQuestion.setMainFuc(questionEditDTO.getMainFuc());
        return questionMapper.updateById(oldQuestion);
    }

    @Override
    public int delete(Long questionId) {
        Question question = getQuestionOrThrow(questionId);
        return questionMapper.deleteById(questionId);

    }
    private Question getQuestionOrThrow(Long questionId) {
        Question question = questionMapper.selectById(questionId);
        if (question == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        return question;
    }
}

