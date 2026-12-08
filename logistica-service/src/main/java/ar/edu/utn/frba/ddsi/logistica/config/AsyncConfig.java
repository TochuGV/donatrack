package ar.edu.utn.frba.ddsi.logistica.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {
  @Bean(name = "generadorRutasExecutor")
  public Executor generadorRutasExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(2);  // Hilos mínimos siempre despiertos
    executor.setMaxPoolSize(5);   // Límite máximo de hilos si hay mucho tráfico
    executor.setQueueCapacity(50); // Cuántas tareas pueden esperar en fila
    executor.setThreadNamePrefix("ProcesarRutasThread-"); // Para identificar en los logs
    executor.initialize();
    return executor;
  }
}