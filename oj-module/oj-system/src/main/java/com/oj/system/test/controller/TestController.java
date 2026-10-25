package com.oj.system.test.controller;


import com.oj.common.redis.service.RedisService;
import com.oj.system.domain.sysuser.SysUser;
import com.oj.system.test.domain.ValidationDTO;
import com.oj.system.test.service.TestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/16 13:01
 */
@RequestMapping("/test")
@RestController
@Slf4j
public class TestController {


    @Autowired
    private TestService testService;

    @Autowired
    private RedisService redisService;
    @GetMapping("/list")
    public List<?> list(){
        return testService.list();

    }

   @GetMapping("/log")
    public String log(){
       log.info("我是info级别的日志");
       log.error("我是error级别的日志");
       return "日志测试";
   }
   @GetMapping("/redisAddAndGet")
    public String redisAddAndGet(){
        SysUser sysUser = new SysUser();
       sysUser.setUserAccount("redisTest");
       redisService.setCacheObject("u", sysUser);
       SysUser us = redisService.getCacheObject("u", SysUser.class);
       return us.toString();
   }


   @GetMapping("/validation")
    public String validation(@Validated ValidationDTO validationDTO){
        return "参数测试";
   }

}

