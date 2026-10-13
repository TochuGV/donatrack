package ar.edu.utn.frba.ddsi.donaciones.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CacheConfig {

  @Bean
  public CacheManager cacheManager() {
    CaffeineCacheManager cacheManager = new CaffeineCacheManager();
    cacheManager.registerCustomCache("stockDonaciones",
      Caffeine.newBuilder()
        .maximumSize(500)
        .expireAfterWrite(Duration.ofMinutes(1))
        .build());
    cacheManager.registerCustomCache("metricasLanding",
      Caffeine.newBuilder()
        .maximumSize(10)
        .expireAfterWrite(Duration.ofDays(1))
        .build());
    return cacheManager;
  }
}