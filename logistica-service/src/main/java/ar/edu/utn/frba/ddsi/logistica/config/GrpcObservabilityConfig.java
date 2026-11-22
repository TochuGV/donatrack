package ar.edu.utn.frba.ddsi.logistica.config;

import io.micrometer.core.instrument.binder.grpc.ObservationGrpcClientInterceptor;
import io.micrometer.observation.ObservationRegistry;
import net.devh.boot.grpc.client.interceptor.GrpcGlobalClientInterceptor;
import net.devh.boot.grpc.common.util.InterceptorOrder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class GrpcObservabilityConfig {

  @GrpcGlobalClientInterceptor
  @Order(InterceptorOrder.ORDER_TRACING_METRICS + 1)
  @ConditionalOnMissingBean(ObservationGrpcClientInterceptor.class)
  public ObservationGrpcClientInterceptor observationGrpcClientInterceptor(ObservationRegistry observationRegistry) {
    return new ObservationGrpcClientInterceptor(observationRegistry);
  }
}
