package com.oj.judge;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/15 12:29
 */
@SpringBootApplication
@MapperScan("com.oj.**.mapper;")

public class OjJudgeApplication {
    public static void main(String[] args) {

        SpringApplication.run(OjJudgeApplication.class, args);
    }
}

