
package com.oj.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/15 12:24
 */
@SpringBootApplication
//@ComponentScan({"com.oj.system", "com.oj.common.redis"})    --Bean未被Spring识别的最终解决方法
@MapperScan("com.oj.**.mapper;")
public class OjSystemApplication {
    public static void main(String[] args) {
        System.setProperty("debug", "true");
        SpringApplication.run(OjSystemApplication.class, args);
    }
}
