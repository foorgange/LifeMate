package com.lifemate;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 应用入口（Spring Boot 启动类）。
 * @MapperScan 扫描 mapper 包；exposeProxy = true 允许在事务方法内通过 AopContext 获取代理对象。
 */
@EnableAspectJAutoProxy(exposeProxy = true)
@EnableScheduling
@MapperScan("com.lifemate.mapper")
@SpringBootApplication
public class LifeMateApplication {
    //
    public static void main(String[] args) {
        SpringApplication.run(LifeMateApplication.class, args);
    }

}
