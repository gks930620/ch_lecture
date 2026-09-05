package com.example.market.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 설정 — 업로드 이미지 URL 매핑
 *
 * 물품 사진은 프로젝트 폴더 밖이 아닌 ./uploads 에 저장된다 (application.yml의 file.upload-dir).
 * 브라우저가 /uploads/파일명 으로 요청하면 이 폴더의 실제 파일을 내려준다.
 * 예: <img src="/uploads/abc.jpg"> → ./uploads/abc.jpg
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir + "/");
    }
}
