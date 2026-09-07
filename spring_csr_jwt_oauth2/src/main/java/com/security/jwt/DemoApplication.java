package com.security.jwt;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		// .env 가 없어도(클론 직후 등) 기동 자체는 되도록 ignoreIfMissing 사용.
		// 단, application.yml 이 ${JWT_SECRET_KEY}, ${KAKAO_CLIENT_ID}, ${GOOGLE_CLIENT_ID},
		// ${GOOGLE_CLIENT_SECRET} 를 참조하므로 이 값들을 .env 나 OS 환경변수로 주지 않으면
		// "Could not resolve placeholder '...'" 로 기동이 실패한다.
		// → 프로젝트 루트의 .env.example 을 .env 로 복사해 값을 채울 것 (설정.txt 참고)
		Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
		dotenv.entries().forEach(entry ->
			System.setProperty(entry.getKey(), entry.getValue())
		);

		SpringApplication.run(DemoApplication.class, args);
	}

}
