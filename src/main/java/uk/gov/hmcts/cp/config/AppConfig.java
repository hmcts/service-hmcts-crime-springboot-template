package uk.gov.hmcts.cp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class AppConfig {

    @Bean
    public RestClient restClient(final OutboundTracingInterceptor outboundTracingInterceptor) {
        return RestClient.builder()
                .requestInterceptor(outboundTracingInterceptor)
                .build();
    }
}
