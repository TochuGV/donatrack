package ar.edu.utn.frba.ddsi.notificaciones.filters;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
  private final JwtParser jwtParser;

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
    String header = request.getHeader("Authorization");
    if (header != null && header.startsWith("Bearer ")) {
      try {
        //parsea el token del header
        Claims claims = this.jwtParser.parseClaimsJws(header.substring(7)).getBody();
        String tipoToken = claims.get("type", String.class);
        //verifica que no sea el token de refresco
        if ("refresh".equals(tipoToken)) {
          response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token de refresco no permitido aquí");
          return;
        }

        // Metodos separados dependiendo si es otro servicio o un usuario
        Authentication auth = "m2m".equals(tipoToken)
            ? procesarTokenSistema(claims)
            : procesarTokenUsuario(claims);

        SecurityContextHolder.getContext().setAuthentication(auth);

      } catch (JwtException | IllegalArgumentException | BadCredentialsException e) {
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido");
        return;
      }
    }
    filterChain.doFilter(request, response);
  }

  private Authentication procesarTokenUsuario(Claims claims) {
    Number userId = claims.get("userId", Number.class);
    if (userId == null) throw new BadCredentialsException("Usuario sin ID");
    //el usuario puede tener roles y permisos
    List<GrantedAuthority> authorities = new ArrayList<>();
    String rol = claims.get("rol", String.class);
    if (rol != null) authorities.add(new SimpleGrantedAuthority("ROLE_" + rol));
    Object permisosClaim = claims.get("permisos");
    if (permisosClaim instanceof Iterable<?> permisos) {
      permisos.forEach(p -> authorities.add(new SimpleGrantedAuthority(String.valueOf(p))));
    }
    return new UsernamePasswordAuthenticationToken(userId.longValue(), null, authorities);
  }

  private Authentication procesarTokenSistema(Claims claims) {
    String subject = claims.getSubject();
    if (subject == null || !subject.startsWith("sistema-")) {
      throw new BadCredentialsException("Subject M2M inválido");
    }
    //otro sistema solo tiene permisos
    List<GrantedAuthority> authorities = new ArrayList<>();
    Object permisosClaim = claims.get("permisos");
    if (permisosClaim instanceof Iterable<?> permisos) {
      permisos.forEach(p -> authorities.add(new SimpleGrantedAuthority(String.valueOf(p))));
    }
    return new UsernamePasswordAuthenticationToken(subject, null, authorities);
  }
}