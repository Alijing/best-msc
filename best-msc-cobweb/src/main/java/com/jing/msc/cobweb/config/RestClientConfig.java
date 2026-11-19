package com.jing.msc.cobweb.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.concurrent.Executors;

/**
 * 南向 HTTP 客户端（RestClient + JDK HttpClient，执行器使用虚拟线程）
 */
@Configuration
public class RestClientConfig {

    private RestClient.Builder newBuilder() {
        HttpClient httpClient = HttpClient.newBuilder()
                .executor(Executors.newVirtualThreadPerTaskExecutor())
                .connectTimeout(Duration.ofSeconds(15))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(60));
        return RestClient.builder().requestFactory(requestFactory);
    }

    @Bean(name = "collectRestClient")
    public RestClient collectRestClient(
            @Value("${best_msc_collect.url:http://127.0.0.1:8000}") String baseUrl) {
        String normalized = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        return newBuilder().baseUrl(normalized).build();
    }

    @Bean(name = "whatsLinkRestClient")
    public RestClient whatsLinkRestClient() {
        return newBuilder().baseUrl("https://whatslink.info").build();
    }
}
