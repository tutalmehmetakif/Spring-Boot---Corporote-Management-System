package com.appointment.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final NavigationInterceptor navigationInterceptor;

    public WebConfig(NavigationInterceptor navigationInterceptor) {
        this.navigationInterceptor = navigationInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(navigationInterceptor)
                .excludePathPatterns("/login", "/logout", "/css/**", "/js/**", "/images/**");
    }
}
