package com.us.example.config;

import com.us.example.interceptor.EncryptIntecepter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.spring4.SpringTemplateEngine;
import org.thymeleaf.spring4.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;
import org.thymeleaf.templateresolver.TemplateResolver;

@Configuration
public class MySpringmvcConfig extends WebMvcConfigurerAdapter{

    @Autowired
    private EncryptIntecepter encryptIntecepter;

    @Override
    public void addInterceptors(InterceptorRegistry registry){
        registry.addInterceptor(encryptIntecepter).addPathPatterns("/encrypt/*");
    }

}
