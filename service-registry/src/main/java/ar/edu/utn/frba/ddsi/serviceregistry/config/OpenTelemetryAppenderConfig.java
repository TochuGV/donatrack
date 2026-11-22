package ar.edu.utn.frba.ddsi.serviceregistry.config;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenTelemetryAppenderConfig implements InitializingBean {

    private final ObjectProvider<OpenTelemetry> openTelemetryProvider;

    public OpenTelemetryAppenderConfig(ObjectProvider<OpenTelemetry> openTelemetryProvider) {
        this.openTelemetryProvider = openTelemetryProvider;
    }

    @Override
    public void afterPropertiesSet() {
        this.openTelemetryProvider.ifAvailable(OpenTelemetryAppender::install);
    }
}
