package ar.edu.utn.frba.ddsi.donaciones.filters;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
  private final JwtParser jwtParser;

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
    String header = request.getHeader("Authorization");
    if (header != null && header.startsWith("Bearer ")) {
      try {
        Claims claims = this.jwtParser.parseClaimsJws(header.substring(7)).getBody();
        Number userId = claims.get("userId", Number.class);

        if ("refresh".equals(claims.get("type"))) {
          response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido");
          return;
        }

        String subject = claims.getSubject();
        Object principal;
        if (userId != null) {
          principal = userId.longValue(); //Es un user
        } else if (subject != null) {
          principal = subject; // Es otro servicio
        } else {
          response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token sin identificador"); //sino es ninguno, salta error 401
          return;
        }

        List<GrantedAuthority> authorities = new ArrayList<>();

        // Extraer Rol solo si existe
        String rol = claims.get("rol", String.class);
        if (rol != null) {
          authorities.add(new SimpleGrantedAuthority("ROLE_" + rol));
        }

        // Extraer Permisos (funciona para ambos)
        Object permisosClaim = claims.get("permisos");
        if (permisosClaim instanceof Iterable<?> permisos) {
          permisos.forEach(permiso -> authorities.add(new SimpleGrantedAuthority(String.valueOf(permiso))));
        }

        // Autenticar
        var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);

      } catch (JwtException | IllegalArgumentException e) {
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido");
        return;
      }
    }
    filterChain.doFilter(request, response);
  }
}
