package com.ch.basic.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 설정 클래스
 *
 * WebMvcConfigurer: Spring MVC의 기본 설정을 커스터마이징할 수 있는 인터페이스
 *   - Interceptor 등록, 정적 리소스 매핑, CORS 설정 등을 여기서 함
 *
 * ※ 이 프로젝트에서는 Interceptor 대신 Spring Security(SecurityFilterChain)가 인증을 담당하므로
 *    Interceptor 등록이 없다. (spring_ssr 프로젝트의 LoginCheckInterceptor와 비교해 볼 것)
 *
 * @Configuration: Spring 설정 클래스 선언
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {


}
