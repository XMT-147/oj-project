
package com.oj.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/15 12:24
 */
@SpringBootApplication
@MapperScan("com.oj.**.mapper;")
public class OjSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(OjSystemApplication.class, args);
    }
}
