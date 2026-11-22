package ar.edu.utn.frba.ddsi.donaciones.config;

import io.micrometer.core.instrument.binder.grpc.ObservationGrpcClientInterceptor;
import io.micrometer.core.instrument.binder.grpc.ObservationGrpcServerInterceptor;
import io.micrometer.observation.ObservationRegistry;
import net.devh.boot.grpc.client.interceptor.GrpcGlobalClientInterceptor;
import net.devh.boot.grpc.common.util.InterceptorOrder;
import net.devh.boot.grpc.server.interceptor.GrpcGlobalServerInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class GrpcObservabilityConfig {

  @GrpcGlobalServerInterceptor
  @Order(InterceptorOrder.ORDER_TRACING_METRICS + 1)
  @ConditionalOnMissingBean(ObservationGrpcServerInterceptor.class)
  public ObservationGrpcServerInterceptor observationGrpcServerInterceptor(ObservationRegistry observationRegistry) {
    return new ObservationGrpcServerInterceptor(observationRegistry);
  }

  @GrpcGlobalClientInterceptor
  @Order(InterceptorOrder.ORDER_TRACING_METRICS + 1)
  @ConditionalOnMissingBean(ObservationGrpcClientInterceptor.class)
  public ObservationGrpcClientInterceptor observationGrpcClientInterceptor(ObservationRegistry observationRegistry) {
    return new ObservationGrpcClientInterceptor(observationRegistry);
  }
}
