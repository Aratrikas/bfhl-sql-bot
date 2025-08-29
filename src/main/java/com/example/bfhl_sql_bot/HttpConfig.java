package com.example.bfhl_sql_bot;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
class HttpConfig {
  @Bean
  WebClient.Builder webClientBuilder() {
    return WebClient.builder();
  }
}
