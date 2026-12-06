package org.example.springboottext.lostfound.common;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final LoginInterceptor loginInterceptor;
    private final CsrfInterceptor csrfInterceptor;

    public WebConfig(LoginInterceptor loginInterceptor, CsrfInterceptor csrfInterceptor) {
        this.loginInterceptor = loginInterceptor;
        this.csrfInterceptor = csrfInterceptor;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/img/**").addResourceLocations("classpath:/img/");
        String uploadPath = "file:" + System.getProperty("user.dir") + File.separator + "uploads" + File.separator;
        registry.addResourceHandler("/uploads/**").addResourceLocations(uploadPath);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(csrfInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/bootstrap5/**", "/css/**", "/js/**", "/img/**", "/uploads/**", "/favicon.ico", "/error");

        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/bootstrap5/**", "/css/**", "/js/**", "/img/**", "/uploads/**", "/favicon.ico", "/error",
                        "/", "/index", "/login", "/register",
                        "/api/auth/login", "/api/auth/register");

        // 注册管理员拦截器
        // 注册管理员拦截器
        registry.addInterceptor(new AdminInterceptor())
                .addPathPatterns("/lost/export", "/api/lost/export"); // 把这两个都拦截上，防止漏网
    }
}