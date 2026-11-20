package ar.edu.utn.frba.ddsi.logistica.config;

import io.micrometer.observation.ObservationRegistry;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

  @Bean
  @Primary
  public RestTemplate restTemplate(ObservationRegistry observationRegistry) {
    RestTemplate restTemplate = new RestTemplate(new JdkClientHttpRequestFactory());
    restTemplate.setObservationRegistry(observationRegistry);
    return restTemplate;
  }

  @Bean("loadBalancedRestTemplate")
  @LoadBalanced
  public RestTemplate loadBalancedRestTemplate(ObservationRegistry observationRegistry) {
    RestTemplate restTemplate = new RestTemplate(new JdkClientHttpRequestFactory());
    restTemplate.setObservationRegistry(observationRegistry);
    return restTemplate;
  }
}