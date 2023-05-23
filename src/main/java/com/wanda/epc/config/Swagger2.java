package com.wanda.epc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@Configuration
@EnableSwagger2
public class Swagger2 {
    // http://localhost:8088/swagger-ui.html
    // http://localhost:8088/doc.html
    // 配置Swagger2核心配置 docket
    @Bean
    public Docket createRestApi() {
        // 指定api类型为SWAGGER_2
        return new Docket(DocumentationType.SWAGGER_2)
                // 用于定于api文档汇总信息
                .apiInfo(apiInfo())
                .select()
                // 指定controller包
                .apis(RequestHandlerSelectors.basePackage("com.side.collect.controller"))
                .paths(PathSelectors.any())
                .build();
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                // 文档页标题
                .title("惠云智慧楼宇系统边端数据采集")
                // 联系人信息
                .contact(new Contact("", "", ""))
                // 描述信息
                .description("惠云智慧楼宇系统边端数据api文档")
                .version("1.0.1")
                .termsOfServiceUrl("")
                .build();
    }
}
