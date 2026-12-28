package com.test.test.common.config;

import java.time.Duration;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * 외부 API(카카오/구글) 호출용 RestTemplate.
 * Bean으로 등록해 두면 테스트에서 외부 서버를 가짜로 바꿔 끼울 수 있다.
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        // 외부 서버가 응답하지 않을 때 우리 서버까지 멈추지 않도록 시간 제한을 둔다
        return builder
                .setConnectTimeout(Duration.ofSeconds(3))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();
    }
}
