package com.tourism.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload-path}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射本地文件目录到 Web 访问路径
        // 浏览器访问: http://localhost:8080/files/xxx.jpg
        // 实际映射到: E:/Projects/ChinaTourism/uploads/xxx.jpg
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:" + uploadPath);
    }
}