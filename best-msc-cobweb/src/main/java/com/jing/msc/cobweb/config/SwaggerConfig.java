package com.jing.msc.cobweb.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author : jing
 * @projectName : best-msc
 * @packageName : com.jing.common.swagger.config
 * @date : 2021/4/22 15:13
 * @description :
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI api(SwaggerProperties properties) {
        return new OpenAPI().info(apiInfo(properties));
    }

    private Info apiInfo(SwaggerProperties properties) {
        return new Info()
                .title(properties.getTitle())
                .description(properties.getDescription())
                .version(properties.getVersion())
                .termsOfService(properties.getTermsOfServiceUrl())
                .contact(properties.getContact())
                .license(properties.getLicense());
    }

}
