
package com.oj.gateway;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * @author: xuming
 * @description: TODO
 * @date: 2026/9/15 12:24
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})

public class OjGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(OjGatewayApplication.class, args);
    }
}
