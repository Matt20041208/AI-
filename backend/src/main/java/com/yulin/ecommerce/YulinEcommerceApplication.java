package com.yulin.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@EnableCaching
@MapperScan(basePackages = "com.yulin.ecommerce.*.mapper")
public class YulinEcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(YulinEcommerceApplication.class, args);
    }

}