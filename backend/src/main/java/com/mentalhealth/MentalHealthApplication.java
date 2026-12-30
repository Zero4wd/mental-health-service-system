package com.mentalhealth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 基于多端协同的大学生心理健康辅助服务系统 - 后端启动类
 */
@SpringBootApplication
@MapperScan("com.mentalhealth.mapper")
public class MentalHealthApplication {

    public static void main(String[] args) {
        SpringApplication.run(MentalHealthApplication.class, args);
    }
}
