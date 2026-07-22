package com.commitlens.core.config;

import com.commitlens.core.security.SecurityProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@ConfigurationPropertiesScan(basePackageClasses = SecurityProperties.class)
public class AppConfig {

    @Bean
    public WebClient diffServiceWebClient(@Value("${commitlens.diff-service.base-url}") String baseUrl) {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }
}
