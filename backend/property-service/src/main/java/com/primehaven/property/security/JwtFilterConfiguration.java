package com.primehaven.property.security;

import com.primehaven.auth.JwtServletAuthorizationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtFilterConfiguration {

    @Bean
    FilterRegistrationBean<JwtServletAuthorizationFilter> jwtAuthorizationFilter(
            @Value("${jwt.secret}") String secret
    ) {
        FilterRegistrationBean<JwtServletAuthorizationFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new JwtServletAuthorizationFilter(secret, "property-service"));
        registration.addUrlPatterns("/api/*");
        registration.setOrder(1);
        return registration;
    }
}
