package com.oj.system.service.exam.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oj.common.core.constants.Constants;
import com.oj.common.core.enums.ResultCode;
import cn.hutool.core.bean.BeanUtil;
import com.github.pagehelper.PageHelper;
import com.oj.common.security.exception.ServiceException;

import com.oj.system.domain.exam.Exam;
import com.oj.system.domain.exam.ExamQuestion;
import com.oj.system.domain.exam.dto.ExamAddDTO;
import com.oj.system.domain.exam.dto.ExamEditDTO;
import com.oj.system.domain.exam.dto.ExamQueryDTO;
import com.oj.system.domain.exam.dto.ExamQuestAddDTO;
import com.oj.system.domain.exam.vo.ExamDetailVO;
import com.oj.system.domain.exam.vo.ExamVO;
import com.oj.system.domain.question.Question;
import com.oj.system.domain.question.vo.QuestionVO;
import com.oj.system.manager.ExamCacheManager;
import com.oj.system.mapper.exam.ExamMapper;
import com.oj.system.mapper.exam.ExamQuestionMapper;
import com.oj.system.mapper.question.QuestionMapper;
import com.oj.system.service.exam.IExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/14 16:57
 */
@Service
public class ExamServiceImpl extends ServiceImpl<ExamQuestionMapper,ExamQuestion> implements IExamService {


    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private ExamQuestionMapper examQuestionMapper;
    @Autowired
    private ExamMapper examMapper;
    @Autowired
    private ExamCacheManager examCacheManager;
    @Override
    public List<ExamVO> list(ExamQueryDTO examQueryDTO) {
        PageHelper.startPage(examQueryDTO.getPageNum(), examQueryDTO.getPageSize());
        return examMapper.selectExamList(examQueryDTO);
    }

    @Override
    public String add(ExamAddDTO examAddDTO) {
        checkExamSaveParams(examAddDTO,null);
        Exam exam=new Exam();
        BeanUtil.copyProperties(examAddDTO,exam);
        examMapper.insert(exam);
        return exam.getExamId().toString();
    }



    @Override
    public boolean questionAdd(ExamQuestAddDTO examQuestAddDTO) {
        //1.先去查数据库里竞赛是否存在
        Exam exam = getExam(examQuestAddDTO.getExamId());
        checkExam(exam);
        if(Constants.TRUE.equals(exam.getStatus())){
            throw new ServiceException(ResultCode.EXAM_IS_PUBLISH);
        }

        //2.查一批 id（Set）→ 循环里每个 id 各查一次（N 次查询）
        Set<Long> examQuestionIdSet= examQuestAddDTO.getQuestionIdSet();
        if(CollectionUtil.isEmpty(examQuestionIdSet)){
            return true;
        }
        //xx
        List<Question> questionList = questionMapper.selectBatchIds(examQuestionIdSet);
        if (CollectionUtil.isEmpty(questionList) || questionList.size() < examQuestionIdSet.size()) {
            throw new ServiceException(ResultCode.EXAM_QUESTION_NOT_EXISTS);
        }
        return saveExamQuestion(exam,examQuestionIdSet );

    }
    @Override
    public int questionDelete(Long examId, Long questionId) {
        //1.先去查数据库里竞赛是否存在
        Exam exam = getExam(examId);
        //2.保证竞赛开始期间不允许编辑
        checkExam(exam);
        if(Constants.TRUE.equals(exam.getStatus())){
            throw new ServiceException(ResultCode.EXAM_IS_PUBLISH);
        }
        return examQuestionMapper.delete(new LambdaQueryWrapper<ExamQuestion>()
                .eq(ExamQuestion::getExamId,examId)
                .eq(ExamQuestion::getQuestionId,questionId));

    }

    @Override
    //加了这@Transactional注解后，Spring 就会把这两个删除动作绑定在一起。
    // 要么同时成功，要么同时失败（回滚），绝对不会出现数据不一致的情况
    @Transactional(rollbackFor = Exception.class)
    public int delete(Long examId) {
        Exam exam = getExam(examId);
        if(Constants.TRUE.equals(exam.getStatus())){
            throw new ServiceException(ResultCode.EXAM_IS_PUBLISH);
        }
        checkExam(exam);

         examQuestionMapper.delete(new LambdaQueryWrapper<ExamQuestion>()
                .eq(ExamQuestion::getExamId,examId));

        return examMapper.deleteById(examId);

    }

    @Override
    public int publish(Long examId) {
        Exam exam = getExam(examId);
        //select count(0) from tb_exam_question where exam_id=#{examId}
        //防止历史竞赛被操作,判断一下
        if(exam.getEndTime().isBefore(LocalDateTime.now())){
            throw new ServiceException(ResultCode.EXAM_IS_FINISH);
        }
        Long count = examQuestionMapper.selectCount(new LambdaQueryWrapper<ExamQuestion>()
                .eq(ExamQuestion::getExamId, examId));
        if(count==null || count<=0){
            throw new ServiceException(ResultCode.EXAM_NOT_HAS_QUESTION);
        }
        exam.setStatus(Constants.TRUE);//若成立,将竞赛的状态字段从0改成1

        //将要新发布的竞赛数据存储到redis中,e:t:l  和 e:d:examId这两个key
        examCacheManager.addCache(exam);
        return examMapper.updateById(exam);//并且同步到数据库
    }

    @Override
    public int cancelPublish(Long examId) {
        Exam exam = getExam(examId); //通过examId去数据库查这条数据的全部信息
        checkExam(exam);//保证竞赛开始期间不允许编辑

        //防止历史竞赛被操作,判断一下
        if(exam.getEndTime().isBefore(LocalDateTime.now())){
            throw new ServiceException(ResultCode.EXAM_IS_FINISH);
        }
        exam.setStatus(Constants.FALSE);//若成立,将竞赛的状态字段从1改成0(取消发布)❤
        //取消发布时,将竞赛数据从redis删除
        examCacheManager.deleteCache(examId);
        return examMapper.updateById(exam);//并且同步到数据库(即更新status)❤
    }

    @Override
    public ExamDetailVO detail(Long examId) {
        ExamDetailVO examDetailVO = new ExamDetailVO();
        Exam exam = getExam(examId);
        BeanUtil.copyProperties(exam,examDetailVO);
        List<ExamQuestion> examQuestionList = examQuestionMapper.selectList(new LambdaQueryWrapper<ExamQuestion>()
                .select(ExamQuestion::getQuestionId)
                .eq(ExamQuestion::getExamId, examId)
                .orderByAsc(ExamQuestion::getQuestionOrder));
        if(CollectionUtil.isEmpty(examQuestionList)){
            return examDetailVO;
        }
        List<Long> questionIdList = examQuestionList.stream().map(ExamQuestion::getQuestionId).toList();
        List<Question> questionList = questionMapper.selectList(new LambdaQueryWrapper<Question>()
                .select(Question::getQuestionId, Question::getTitle, Question::getDifficulty)
                .in(Question::getQuestionId, questionIdList));

//        List<QuestionVO> questionVOList = new ArrayList<>();
        List<QuestionVO> questionVOList = BeanUtil.copyToList(questionList,QuestionVO.class);
        examDetailVO.setExamQuestionList(questionVOList);
        return examDetailVO;
    }

    @Override
    public int edit(ExamEditDTO examEditDTO) {
        Exam exam = getExam(examEditDTO.getExamId());
        if(Constants.TRUE.equals(exam.getStatus())){
            throw new ServiceException(ResultCode.EXAM_IS_PUBLISH);
        }
        checkExam(exam);
        checkExamSaveParams(examEditDTO,examEditDTO.getExamId());
        exam.setTitle(examEditDTO.getTitle());
        exam.setStartTime(examEditDTO.getStartTime());
        exam.setEndTime(examEditDTO.getEndTime());
        return examMapper.updateById(exam);

    }



    private void checkExamSaveParams(ExamAddDTO examSaveDTO,Long examId) {
        //1.先查数据库该数据是否已存在
        List<Exam> examList = examMapper
                .selectList(new LambdaQueryWrapper<Exam>()
                .eq(Exam::getTitle, examSaveDTO.getTitle())
                        .ne(examId != null,Exam::getExamId, examId));

        if(CollectionUtil.isNotEmpty(examList)){
            throw new ServiceException(ResultCode.FAILED_ALREADY_EXISTS);
        }
        //2.开始时间
        if (examSaveDTO.getStartTime().isBefore(LocalDateTime.now())) {
            throw new ServiceException(ResultCode.EXAM_START_TIME_BEFORE_CURRENT_TIME);
        }
        //3.结束时间
        if (examSaveDTO.getStartTime().isAfter(examSaveDTO.getEndTime())) {
            throw new ServiceException(ResultCode.EXAM_START_TIME_AFTER_END_TIME);
        }
    }

    private void checkExam(Exam exam){
        //保证竞赛开始期间不允许编辑
        if(exam.getStartTime().isBefore(LocalDateTime.now())){
            throw new ServiceException(ResultCode.EXAM_STARTED);
        }
    }

    private boolean saveExamQuestion(Exam exam,Set<Long> questionIdSet) {
        int num=1;
        List<ExamQuestion> examQuestionList = new ArrayList<>();
        for(Long questionId: questionIdSet){
            ExamQuestion examQuestion = new ExamQuestion();
            examQuestion.setExamId(exam.getExamId());
            examQuestion.setQuestionId(questionId);
            examQuestion.setQuestionOrder(num++);
            examQuestionList.add(examQuestion);
//            examQuestionMapper.insert(examQuestion);
        }
        return saveBatch(examQuestionList);//批量插入操作,extends继承ServiceImpl<ExamQuestionMapper,ExamQuestion>来实现
    }

    //通过examId去数据库查这条数据的全部信息
    private Exam getExam(Long examId) {
        Exam exam = examMapper.selectById(examId);
        if(exam==null){
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        return exam;
    }
}

