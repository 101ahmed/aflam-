package com.aflam.config;

import com.aflam.tmdb.TmdbProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class TmdbClientConfig {

  @Bean
  public RestClient tmdbRestClient(TmdbProperties properties) {
    return RestClient.builder()
        .baseUrl(properties.getBaseUrl())
        .build();
  }
}
