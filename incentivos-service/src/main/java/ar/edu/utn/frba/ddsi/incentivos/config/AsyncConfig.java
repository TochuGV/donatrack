package ar.edu.utn.frba.ddsi.incentivos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {
  @Bean("n8nExecutor")
  public TaskExecutor n8nExecutor() {
    ThreadPoolTaskExecutor exec = new ThreadPoolTaskExecutor();
    exec.setCorePoolSize(3);
    exec.setMaxPoolSize(10);
    exec.setQueueCapacity(50);
    exec.setThreadNamePrefix("n8n-");
    exec.initialize();
    return exec;
  }
}