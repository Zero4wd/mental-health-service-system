package com.mentalhealth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 文档配置（Swagger UI: /swagger-ui.html，接口描述: /v3/api-docs）
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI mentalHealthOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("大学生心理健康辅助服务系统 - 后端 API")
                .description("基于多端协同的心理健康辅助服务平台后端接口文档（学生端 / 心理服务人员端 / 管理端）")
                .version("1.0.0"));
    }
}
