package ar.edu.utn.frba.ddsi.autenticacion.config;

import ar.edu.utn.frba.ddsi.autenticacion.filters.JwtAuthenticationFilter;
import ar.edu.utn.frba.ddsi.autenticacion.utils.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtUtil jwtUtil) throws Exception {
    http
      .csrf(AbstractHttpConfigurer::disable)
      .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(auth -> {
        auth.requestMatchers(HttpMethod.GET,
          "/actuator/health",
          "/actuator/health/**",
          "/actuator/info",
          "/actuator/prometheus"
        ).permitAll();
        auth.requestMatchers("/health", "/auth", "/auth/refresh").permitAll();
        auth.requestMatchers("/actuator/health", "/actuator/info").permitAll();
        auth.anyRequest().authenticated();
      })
      .addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);
    return http.build();
  }

  @Bean // Se genera una única instancia global para utilizar BCrypt.
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
