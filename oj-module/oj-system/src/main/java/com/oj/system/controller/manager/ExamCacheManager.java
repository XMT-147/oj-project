package com.oj.system.controller.manager;

import com.oj.common.core.constants.CacheConstants;
import com.oj.common.redis.service.RedisService;
import com.oj.system.domain.exam.Exam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/10/28 11:47
 *
 * 这里存的都是redis缓存的封装方法
 */

//操作Exam缓存的方法封装成类
@Component
public class ExamCacheManager {

    @Autowired
    private RedisService redisService;


    //新增exam缓存
    public void addCache(Exam exam) {
        //左插入list数据结构,存未完竞赛列表
        redisService.leftPushForList(getExamListKey(), exam.getExamId());//(key=e:t:l:,value=examId)
        //存竞赛详情信息
        redisService.setCacheObject(getDetailKey(exam.getExamId()), exam);//(key=e:d: examId ,value=exam这个对象(所有的详细信息))
        //不用存历史竞赛,懂你ins
    }

    //删除exam缓存
    public void deleteCache(Long examId) {//examId(前端传来的)
        //跑到 Redis 的“未完成竞赛列表”（e:t:l:）里，把 examId(redis已有的) 这个 ID 找出来并删掉
        redisService.removeForList(getExamListKey(), examId);
        //把 Redis 里这场竞赛的“详细档案”彻底删掉。
        redisService.deleteObject(getDetailKey(examId));
    }

    //未完竞赛列表
    private String getExamListKey() {
        return CacheConstants.EXAM_UNFINISHED_LIST;//e:t:l:
    }

    //竞赛详情信息
    private String getDetailKey(Long examId) {
        return CacheConstants.EXAM_DETAIL + examId;  //e:d: examId
    }
}

