package com.ducquyet.ecommerce_platform.modules.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class CorsConfig {
    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${client.host}") String CLIENT_HOST) {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.addAllowedOrigin(CLIENT_HOST);
        corsConfiguration.setAllowedMethods(List.of(
                "GET","POST","PUT","DELETE"
        ));
        corsConfiguration.setAllowCredentials(true);
        var urlSource=new UrlBasedCorsConfigurationSource();
        urlSource.registerCorsConfiguration("/**",corsConfiguration);
        return urlSource;
    }
}
