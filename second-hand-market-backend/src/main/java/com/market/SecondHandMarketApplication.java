package com.market;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 二手市场系统启动类
 */
@SpringBootApplication
@MapperScan("com.market.module.*.mapper")
public class SecondHandMarketApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecondHandMarketApplication.class, args);
        System.out.println("========================================");
        System.out.println("二手市场系统启动成功！");
        System.out.println("接口文档: http://localhost:8080/api/v1");
        System.out.println("========================================");
    }
}
