package com.aflam;

import com.aflam.tmdb.TmdbProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(TmdbProperties.class)
public class AflamApiApplication {

  public static void main(String[] args) {
    SpringApplication.run(AflamApiApplication.class, args);
  }
}
