package ar.edu.utn.frba.ddsi.donaciones.config;

import ar.edu.utn.frba.ddsi.donaciones.filters.JwtAuthenticationFilter;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

  @Bean
  public JwtParser jwtParser(@Value("${jwt.secret}") String secret) {
    return Jwts.parserBuilder()
      .setSigningKey(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
      .build();
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtParser jwtParser) {
    http
      .csrf(AbstractHttpConfigurer::disable)
      .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(auth -> {

        // Endpoints internos de Actuator (Healthchecks y Observabilidad)
        auth.requestMatchers(HttpMethod.GET,
          "/actuator/health",
          "/actuator/health/**",
          "/actuator/info",
          "/actuator/prometheus"
        ).permitAll();

        // Permites los GET públicos explícitamente acotados
        auth.requestMatchers(HttpMethod.GET,
          "/actuator/health",
          "/actuator/info",
          "/donaciones/metricas/landing",
          "/donaciones/metricas",
          "/necesidades/**",
          "/entidades-beneficiarias/resumen",
          "/entidades-beneficiarias/*/donaciones-recibidas",
          "/categorias/**",
          "/subcategorias/**",
          "/personas-humanas/activacion",
          "/personas-juridicas/activacion"
        ).permitAll();
        // Todo lo demás requiere autenticación
        auth.anyRequest().authenticated();

      })
      .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
      .addFilterBefore(new JwtAuthenticationFilter(jwtParser), UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }
}
