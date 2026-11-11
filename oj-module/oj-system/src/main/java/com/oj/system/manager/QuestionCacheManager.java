package com.oj.system.manager;


import com.oj.common.core.constants.CacheConstants;

import com.oj.common.redis.service.RedisService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/11/5 17:00
 *
 * 当从数据库查出的数据同步到redis缓存时,管理端在此刻添加或删除了题目,会影响题目是顺序
 * 所以需要在增删后立刻同步到缓存中
 */

@Component
public class QuestionCacheManager {

    @Autowired
    private RedisService redisService;


    public void addCache(Long questionId){
        redisService.leftPushForList(CacheConstants.QUESTION_LIST,questionId);
    }

    public void deleteCache(Long questionId){
        redisService.removeForList(CacheConstants.QUESTION_LIST,questionId);
    }
}


