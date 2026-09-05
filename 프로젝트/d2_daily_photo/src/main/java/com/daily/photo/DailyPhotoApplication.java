package com.daily.photo;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DailyPhotoApplication {

    public static void main(String[] args) {
        // .env 파일 로드 (spring_csr_jwt_access_refresh 강의와 같은 방식)
        // 이 프로젝트는 .env 가 없어도 실행되도록 ignoreIfMissing() 을 붙였다.
        // (jwt.secret 은 application.yml 에 로컬 기본값이 있고, OAuth2 키는 아직 코드가 없어서 필수가 아님)
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        dotenv.entries().forEach(entry ->
            System.setProperty(entry.getKey(), entry.getValue())
        );

        SpringApplication.run(DailyPhotoApplication.class, args);
    }
}
