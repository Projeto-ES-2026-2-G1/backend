package com.projeto.backend.config;

import com.projeto.backend.security.DpopAuthenticationFilter;
import com.projeto.backend.security.DpopProofService;
import com.projeto.backend.security.UserPathOwnershipInterceptor;
import com.projeto.backend.services.AccessTokenService;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class DpopSecurityConfig {

    @Bean
    public FilterRegistrationBean<DpopAuthenticationFilter> dpopAuthenticationFilter(
            DpopProofService dpopProofService,
            AccessTokenService accessTokenService) {
        FilterRegistrationBean<DpopAuthenticationFilter> registration =
                new FilterRegistrationBean<>(new DpopAuthenticationFilter(dpopProofService, accessTokenService));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registration;
    }

    @Bean
    public WebMvcConfigurer userPathOwnershipConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(new UserPathOwnershipInterceptor());
            }
        };
    }
}
