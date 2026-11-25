package com.oj.friend.service.question.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.oj.common.core.constants.Constants;
import com.oj.common.core.domain.TableDataInfo;
import com.oj.friend.domain.question.Question;
import com.oj.friend.domain.question.dto.QuestionQueryDTO;
import com.oj.friend.domain.question.es.QuestionES;
import com.oj.friend.domain.question.vo.QuestionDetailVO;
import com.oj.friend.domain.question.vo.QuestionVO;
import com.oj.friend.elasticsearch.QuestionRepository;
import com.oj.friend.manager.QuestionCacheManager;
import com.oj.friend.mapper.question.QuestionMapper;
import com.oj.friend.mapper.user.UserSubmitMapper;
import com.oj.friend.service.question.IQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/2 11:21
 */
@Service
public class QuestionServiceImpl implements IQuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private QuestionCacheManager questionCacheManager;

    @Autowired
    private UserSubmitMapper userSubmitMapper;


    @Override
    public TableDataInfo list(QuestionQueryDTO questionQueryDTO) {
        long count=questionRepository.count();
        if (count <= 0) {
            refreshQuestion();
        }
        //这里无论数据库有无数据,都已经同步到ES了,接下来只需要查ES就行了
        Sort sort = Sort.by(Sort.Direction.DESC, "questionId");
        Pageable pageable= PageRequest.of(questionQueryDTO.getPageNum()-1, questionQueryDTO.getPageSize(),sort);
        Integer difficulty=questionQueryDTO.getDifficulty();
        String keyword=questionQueryDTO.getKeyword();
        Page<QuestionES> questionESPage;
        if(difficulty==null && StrUtil.isEmpty(keyword)){
            questionESPage = questionRepository.findAll(pageable);
        }else if(StrUtil.isEmpty(keyword)){
            questionESPage=questionRepository.findQuestionByDifficulty(difficulty,pageable);
        }else if(difficulty==null){
            questionESPage=questionRepository.findByTitleOrContent(keyword,keyword,pageable);
        }else{
            questionESPage=questionRepository.findByTitleOrContentAndDifficulty(keyword,keyword,difficulty,pageable);
        }
        long total = questionESPage.getTotalElements();
        if(total==0){
            return TableDataInfo.empty();
        }
        List<QuestionES> questionESList = questionESPage.getContent();
        List<QuestionVO> questionVOList = BeanUtil.copyToList(questionESList, QuestionVO.class);
        return TableDataInfo.success(questionVOList,total);
    }

    //热榜功能
    @Override
    public List<QuestionVO> hotList() {
        Long total = questionCacheManager.getHostListSize();
        List<Long> hotQuestionIdList;
        if (total == null || total <= 0) {
            PageHelper.startPage(Constants.HOST_QUESTION_LIST_START, Constants.HOST_QUESTION_LIST_END);
            hotQuestionIdList = userSubmitMapper.selectHotQuestionList();
            questionCacheManager.refreshHotQuestionList(hotQuestionIdList);
        } else {
            hotQuestionIdList = questionCacheManager.getHostList();
        }
        return assembleQuestionVOList(hotQuestionIdList);
    }


    private List<QuestionVO> assembleQuestionVOList(List<Long> hotQuestionIdList) {
        if (CollectionUtil.isEmpty(hotQuestionIdList)) {
            return new ArrayList<>();
        }
        List<QuestionVO> resultList = new ArrayList<>();
        for (Long questionId : hotQuestionIdList) {
            QuestionVO questionVO = new QuestionVO();
            QuestionDetailVO detail = detail(questionId);
            questionVO.setTitle(detail.getTitle());
            resultList.add(questionVO);
        }
        return resultList;
    }

    @Override
    public QuestionDetailVO detail(Long questionId) {
        //先从ES里查数据
        QuestionES questionES = questionRepository.findById(questionId).orElse(null);
        QuestionDetailVO questionDetailVO=new QuestionDetailVO();
        if(questionES!=null){
            //命中则用 BeanUtil.copyProperties 把 ES 实体属性拷贝到 VO，直接返回
            BeanUtil.copyProperties(questionES,questionDetailVO);
            return questionDetailVO;
        }
        //再从数据库查
        Question question = questionMapper.selectById(questionId);
        if(question==null){
            return null;
        }
        refreshQuestion();//将数据库同步到ES
        BeanUtil.copyProperties(question,questionDetailVO);
        return questionDetailVO;
    }

    @Override
    public String preQuesiton(Long questionId) {
        Long listSize=questionCacheManager.getListSize();
        if(listSize==null || listSize<=0){
            questionCacheManager.refreshCache();
        }
        return questionCacheManager.preQuestion(questionId).toString();

    }

    @Override
    public String nextQuesiton(Long questionId) {
        Long listSize=questionCacheManager.getListSize();
        if(listSize==null || listSize<=0){
            questionCacheManager.refreshCache();
        }
        return questionCacheManager.nextQuesiton(questionId).toString();
    }




    //若查ES查不出来,则先将数据库的数据同步到ES
    private void refreshQuestion() {
        List<Question> questionList = questionMapper.selectList(new LambdaQueryWrapper<Question>());
        if(CollectionUtil.isEmpty(questionList)){
            return;
        }
        List<QuestionES> questionESList = BeanUtil.copyToList(questionList, QuestionES.class);
        questionRepository.saveAll(questionESList);
    }
}

