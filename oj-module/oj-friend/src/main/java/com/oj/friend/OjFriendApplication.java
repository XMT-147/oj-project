package com.oj.friend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/15 12:29
 */
@SpringBootApplication
@MapperScan("com.oj.**.mapper;")
public class OjFriendApplication {

    public static void main(String[] args) {
        SpringApplication.run(OjFriendApplication.class, args);
    }
}

