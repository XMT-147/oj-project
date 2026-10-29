package com.oj.job.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oj.common.core.constants.CacheConstants;
import com.oj.common.core.constants.Constants;
import com.oj.common.redis.service.RedisService;
import com.oj.job.domain.exam.Exam;
import com.oj.job.mapper.exam.ExamMapper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/29 12:48
 */
@Component
@Slf4j
public class ExamXxlJob {

    @Autowired
    private ExamMapper examMapper;

    @Autowired
    private RedisService redisService;

    @XxlJob("examListOrganizeHandler")
    public void examListOrganizeHandler(){
        //写定时执行的逻辑:  统计哪些竞赛应该存入未完善的列表中, 哪些竞赛应该存入历史竞赛列表中,统计出来了之后,再存入对应的缓存中
   log.info("examListOrganizeHandler");
    List<Exam> unfinishList= examMapper.selectList(new LambdaQueryWrapper<Exam>()
                            .select(Exam::getExamId, Exam::getTitle, Exam::getStartTime, Exam::getEndTime)
                            .gt(Exam::getEndTime, LocalDateTime.now())
                            .eq(Exam::getStatus, Constants.TRUE)
                            .orderByDesc(Exam::getCreateTime));
        refreshCache(unfinishList,CacheConstants.EXAM_UNFINISHED_LIST);

    List<Exam> historyList = examMapper.selectList(new LambdaQueryWrapper<Exam>()
                            .select(Exam::getExamId, Exam::getTitle, Exam::getStartTime, Exam::getEndTime)
                            .le(Exam::getEndTime, LocalDateTime.now())
                            .eq(Exam::getStatus, Constants.TRUE)
                            .orderByDesc(Exam::getCreateTime));
        refreshCache(historyList,CacheConstants.EXAM_HISTORY_LIST);
    }

    //刷新redis缓存逻辑
    public void refreshCache(List<Exam> examList,String examListKey) {
        if (CollectionUtil.isEmpty(examList)) {
            return;
        }

        Map<String, Exam> examMap = new HashMap<>();
        List<Long> examIdList = new ArrayList<>();
        for (Exam exam : examList) {
            examMap.put(getDetailKey(exam.getExamId()), exam);
            examIdList.add(exam.getExamId());
        }
        redisService.multiSet(examMap);  //刷新详情缓存
        redisService.deleteObject(examListKey);
        redisService.rightPushAll(examListKey, examIdList);      //刷新列表缓存
    }

    private String getDetailKey(Long examId) {
        return CacheConstants.EXAM_DETAIL + examId;
    }
}

