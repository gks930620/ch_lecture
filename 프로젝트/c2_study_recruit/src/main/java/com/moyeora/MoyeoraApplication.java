package com.moyeora;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 모여라 스터디 — 스터디 모집 서비스 (구간 C 미니 프로젝트 C-2 참고 구현)
 *
 * 스택: Spring Boot SSR(Thymeleaf) + JPA(H2) + Spring Security(세션 로그인) + WebSocket(STOMP)
 */
@SpringBootApplication
public class MoyeoraApplication {

    public static void main(String[] args) {
        SpringApplication.run(MoyeoraApplication.class, args);
    }
}
