package com.vms_backend.vms_backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class WhatsAppConfig {

    @Value("${omixo.whatsapp.base-url}")
    private String baseUrl;

    @Value("${omixo.whatsapp.api-key}")
    private String apiKey;

    @Value("${omixo.whatsapp.connect-timeout:10000}")
    private int connectTimeout;

    @Value("${omixo.whatsapp.read-timeout:30000}")
    private int readTimeout;

    @Bean(name = "omixoRestTemplate")
    public RestTemplate omixoRestTemplate() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);

        RestTemplate restTemplate = new RestTemplate(factory);

        restTemplate.getInterceptors().add((request, body, execution) -> {

            HttpHeaders headers = request.getHeaders();

            headers.set("X-API-Key", apiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(
                    java.util.Collections.singletonList(
                            MediaType.APPLICATION_JSON
                    )
            );

            return execution.execute(request, body);
        });

        return restTemplate;
    }

    @Bean(name = "omixoBaseUrl")
    public String omixoBaseUrl() {
        return baseUrl;
    }
}
