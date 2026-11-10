package com.oj.friend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/15 12:29
 */
@SpringBootApplication
@MapperScan("com.oj.**.mapper;")
@EnableFeignClients(basePackages = "com.oj.api")
public class OjFriendApplication {

    public static void main(String[] args) {
        SpringApplication.run(OjFriendApplication.class, args);
    }
}

