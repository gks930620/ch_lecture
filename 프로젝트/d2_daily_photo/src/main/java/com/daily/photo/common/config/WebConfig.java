package com.daily.photo.common.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 업로드된 사진 파일 서빙 설정 (spring_csr_final 강의와 같은 방식)
 * /uploads/xxx.jpg 요청이 오면 프로젝트 루트의 uploads 폴더에서 파일을 찾아 준다.
 */
@Configuration
@Slf4j
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Path.toUri()를 사용해 OS에 관계없이 올바른 file:// URL 생성
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        String resourceLocation = uploadPath.toUri().toString();
        if (!resourceLocation.endsWith("/")) {
            resourceLocation += "/";
        }

        log.info("파일 업로드 폴더: {}", uploadPath);

        registry.addResourceHandler("/uploads/**")
            .addResourceLocations(resourceLocation);
    }
}
