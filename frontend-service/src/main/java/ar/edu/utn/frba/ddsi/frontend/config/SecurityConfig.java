package ar.edu.utn.frba.ddsi.frontend.config;

import ar.edu.utn.frba.ddsi.frontend.providers.CustomAuthProvider;
import java.util.Objects;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@EnableMethodSecurity
@Configuration
public class SecurityConfig {

  @Bean
  public AuthenticationManager authManager(HttpSecurity http, CustomAuthProvider provider) {
    return http.getSharedObject(AuthenticationManagerBuilder.class)
      .authenticationProvider(provider)
      .build();
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) {
    http
      .authorizeHttpRequests(auth -> auth
        .requestMatchers("/", "/login", "/activar-cuenta", "/activar-cuenta/**", "/registrarse/**", "/registro-entidad/**", "/mapa-entidades", "/mapa-entidades/**", "/mapa-entregas", "/landing", "/legales", "/privacidad", "/terminos", "/401", "/403", "/404", "/mantenimiento", "/css/**", "/js/**", "/vendor/**", "/images/**", "/fonts/**", "/uploads/**").permitAll()
        .anyRequest().authenticated()
      )
      .formLogin(form -> form
        .loginPage("/login")
        .failureUrl("/login?error")
        .permitAll()
        .successHandler(customSuccessHandler())
      )
      .logout(logout -> logout
        .logoutUrl("/logout")
        .logoutSuccessUrl("/login?logout")
        .permitAll()
      )
      .exceptionHandling(ex -> ex
        .authenticationEntryPoint((request, response, authException) ->
          response.sendRedirect("/login?unauthorized")
        )
        .accessDeniedHandler((request, response, accessDeniedException) ->
          response.sendRedirect("/403")
        )
      );

    return http.build();
  }

  @Bean
  public AuthenticationSuccessHandler customSuccessHandler() {
    return (request, response, authentication) -> {

      String rol = authentication.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .filter(Objects::nonNull)
        .filter(auth -> auth.startsWith("ROLE_"))
        .findFirst()
        .orElse("ROLE_DESCONOCIDO");

      switch (rol) {
        case "ROLE_DONANTE":
          response.sendRedirect("/donantes/dashboard");
          break;
        case "ROLE_ENTIDAD_BENEFICIARIA":
          response.sendRedirect("/entidades-beneficiarias/dashboard");
          break;
        case "ROLE_ADMIN":
          response.sendRedirect("/admin/historial-donaciones");
          break;
        default:
          response.sendRedirect("/");
          break;
      }
    };
  }
}
