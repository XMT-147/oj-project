package com.oj.friend.service.exam.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oj.common.core.constants.Constants;
import com.oj.common.core.domain.TableDataInfo;
import com.oj.common.core.utils.ThreadLocalUtil;
import com.oj.friend.domain.exam.dto.ExamQueryDTO;
import com.oj.friend.domain.exam.dto.ExamRankDTO;
import com.oj.friend.domain.exam.vo.ExamRankVO;
import com.oj.friend.domain.exam.vo.ExamVO;
import com.oj.friend.domain.user.vo.UserVO;
import com.oj.friend.manager.ExamCacheManager;
import com.oj.friend.manager.QuestionCacheManager;
import com.oj.friend.manager.UserCacheManager;
import com.oj.friend.mapper.exam.ExamMapper;
import com.oj.friend.mapper.user.UserExamMapper;
import com.oj.friend.service.exam.IExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/27 23:46
 */
@Service
public class ExamServiceImpl implements IExamService {

    @Autowired
    private ExamMapper examMapper;
    @Autowired
    private ExamCacheManager examCacheManager;
    @Autowired
    private QuestionCacheManager questionCacheManager;

    @Autowired
    private UserExamMapper userExamMapper;

    @Autowired
    private UserCacheManager userCacheManager;


    //从数据库当中去查询竞赛列表数据
    @Override
    public List<ExamVO> list(ExamQueryDTO examQueryDTO) {
        //PageHelper:分页插件
        PageHelper.startPage(examQueryDTO.getPageNum(), examQueryDTO.getPageSize());
        return examMapper.selectExamList(examQueryDTO);
    }

    @Override
    public TableDataInfo redisList(ExamQueryDTO examQueryDTO) {
        //从redis当中获取竞赛列表的数据
        Long total  = examCacheManager.getListSize(examQueryDTO.getType(), null);
        List<ExamVO> examVOList;
        if(total==null || total <=0){//若redis中查不到,则去数据库中查
            examVOList=list(examQueryDTO);//从数据库当中去查询竞赛列表数据
            examCacheManager.refreshCache(examQueryDTO.getType(),null);//刷新缓存(redis),将数据库中查到的结果同步到缓存中(redis)
            total = new PageInfo<>(examVOList).getTotal();//从数据库中查总页数
        }else{//若redis中查到了,则直接从redis(缓存)中拿数据
            examVOList = examCacheManager.getExamVOList(examQueryDTO, null);
            total  = examCacheManager.getListSize(examQueryDTO.getType(), null);

        }
        if(CollectionUtil.isEmpty(examVOList)){
            return TableDataInfo.empty();
        }
        assembleExamVOList(examVOList);

        return TableDataInfo.success(examVOList,total);
    }

    //竞赛排名
    @Override
    public TableDataInfo rankList(ExamRankDTO examRankDTO) {
        Long total  = examCacheManager.getRankListSize(examRankDTO.getExamId());
        List<ExamRankVO> examRankVOList;
        if(total==null || total <=0){//若redis中查不到,则去数据库中查
            PageHelper.startPage(examRankDTO.getPageNum(), examRankDTO.getPageSize());

            examRankVOList=userExamMapper.selectExamRankList(examRankDTO.getExamId());
            examCacheManager.refreshExamRankCache(examRankDTO.getExamId());//刷新缓存(redis),将数据库中查到的结果同步到缓存中(redis)
            total = new PageInfo<>(examRankVOList).getTotal();//从数据库中查总页数
        }else{//若redis中查到了,则直接从redis(缓存)中拿数据
            examRankVOList = examCacheManager.getExamRankList(examRankDTO);
        }
        if(CollectionUtil.isEmpty(examRankVOList)){
            return TableDataInfo.empty();
        }
        assembleExamRankVOList(examRankVOList);

        return TableDataInfo.success(examRankVOList,total);
    }


    //获取竞赛中的第一题,就可以根据下一题的实现逻辑来知道每个竞赛的题目列表
    @Override
    public String getFirstQuestion(Long examId) {
        checkAndRefresh(examId);
        return examCacheManager.getFirstQuestion(examId).toString();
    }

    @Override
    public String preQuesiton(Long examId, Long questionId) {
        checkAndRefresh(examId);
        return examCacheManager.preQuestion(examId,questionId).toString();
    }

    @Override
    public String nextQuestion(Long examId, Long questionId) {
        checkAndRefresh(examId);
        return examCacheManager.nextQuestion(examId,questionId).toString();
    }



    private void assembleExamVOList(List<ExamVO> examVOList) {
        Long userId = ThreadLocalUtil.get(Constants.USER_ID, Long.class);
        List<Long> userExamIdList = examCacheManager.getAllUserExamList(userId);
        if(CollectionUtil.isEmpty(userExamIdList)){
            return;
        }
        for(ExamVO examVO : examVOList){
            if(userExamIdList.contains(examVO.getExamId())){
                examVO.setEnter(true);
            }
        }
    }

    private void assembleExamRankVOList(List<ExamRankVO> examRankVOList) {
        if (CollectionUtil.isEmpty(examRankVOList)) {
            return;
        }
        for (ExamRankVO examRankVO : examRankVOList) {
            Long userId = examRankVO.getUserId();
            UserVO user = userCacheManager.getUserById(userId);
            examRankVO.setNickName(user.getNickName());
        }
    }


        private void checkAndRefresh (Long examId){
            Long listSize = examCacheManager.getExamQuestionListSize(examId);
            if (listSize == null || listSize <= 0) {
                examCacheManager.refreshExamQuestionCache(examId);

            }
        }
    }



