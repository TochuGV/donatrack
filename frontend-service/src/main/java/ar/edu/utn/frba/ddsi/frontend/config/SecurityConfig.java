package ar.edu.utn.frba.ddsi.frontend.config;

import ar.edu.utn.frba.ddsi.frontend.providers.CustomAuthProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.savedrequest.NullRequestCache;

@EnableMethodSecurity
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

  private static final String[] RECURSOS_ESTATICOS = {
      "/css/**", "/js/**", "/vendor/**", "/images/**", "/fonts/**", "/uploads/**", "/favicon.ico"
  };

  private static final String[] RUTAS_PUBLICAS = {
      "/", "/login", "/error", "/activar-cuenta", "/activar-cuenta/**", "/registrarse/**", "/registro-entidad/**",
      "/mapa-entidades", "/mapa-entidades/**", "/mapa-entregas",
      "/landing", "/legales", "/privacidad", "/terminos",
      "/401", "/403", "/404", "/mantenimiento", "/dev/**",
      "/health", "/actuator/health", "/actuator/info"
  };

  private final RoleBasedAuthenticationSuccessHandler successHandler;

  @Bean
  public AuthenticationManager authManager(HttpSecurity http, CustomAuthProvider provider) {
    return http.getSharedObject(AuthenticationManagerBuilder.class)
        .authenticationProvider(provider)
        .build();
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(csrf -> csrf
            .ignoringRequestMatchers("/internal/imagenes/insignias")
        )
        .requestCache(cache -> cache
            .requestCache(new NullRequestCache())
        )
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(HttpMethod.POST, "/internal/imagenes/insignias").permitAll()
            .requestMatchers(HttpMethod.GET,
                "/actuator/health",
                "/actuator/health/**",
                "/actuator/info",
                "/actuator/prometheus"
            ).permitAll()
            .requestMatchers(RECURSOS_ESTATICOS).permitAll()
            .requestMatchers(RUTAS_PUBLICAS).permitAll()
            .anyRequest().authenticated()
        )
        .formLogin(form -> form
            .loginPage("/login")
            .failureUrl("/login?error")
            .successHandler(successHandler)
            .permitAll()
        )
        .logout(logout -> logout
            .logoutUrl("/logout")
            .logoutSuccessUrl("/login?logout")
            .permitAll()
        )
        .exceptionHandling(ex -> ex
            .authenticationEntryPoint((request, response, authException) ->
                response.sendRedirect("/401"))
            .accessDeniedPage("/403")
        );

    return http.build();
  }
}
