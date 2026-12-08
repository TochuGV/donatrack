package ar.edu.utn.frba.ddsi.donaciones.filters;

import io.grpc.ForwardingServerCallListener;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Status;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.interceptor.GrpcGlobalServerInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class GrpcAuthenticationFilter {

  private final JwtParser jwtParser;

  private static final Metadata.Key<String> AUTHORIZATION_KEY =
      Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER);

  @GrpcGlobalServerInterceptor
  public ServerInterceptor jwtGrpcServerInterceptor() {
    return new ServerInterceptor() {
      @Override
      public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
          ServerCall<ReqT, RespT> call,
          Metadata headers,
          ServerCallHandler<ReqT, RespT> next) {

        String metodo = call.getMethodDescriptor().getFullMethodName();
        String header = headers.get(AUTHORIZATION_KEY);
        if (header == null || !header.startsWith("Bearer ")) {
          log.warn("Autenticación gRPC rechazada | metodo={} motivo=token_faltante", metodo);
          call.close(Status.UNAUTHENTICATED.withDescription("Falta token Bearer en metadata gRPC"), new Metadata());
          return new ServerCall.Listener<>() {};
        }

        Authentication authentication;
        try {
          Claims claims = jwtParser.parseClaimsJws(header.substring(7)).getBody();

          if (!"m2m".equals(claims.get("type", String.class))) {
            log.warn("Autenticación gRPC rechazada | metodo={} motivo=tipo_no_m2m", metodo);
            call.close(Status.UNAUTHENTICATED.withDescription("Se requiere un token M2M"), new Metadata());
            return new ServerCall.Listener<>() {};
          }

          String subject = claims.getSubject();
          if (subject == null || !subject.startsWith("sistema-")) {
            log.warn("Autenticación gRPC rechazada | metodo={} motivo=subject_invalido", metodo);
            call.close(Status.UNAUTHENTICATED.withDescription("Subject M2M inválido"), new Metadata());
            return new ServerCall.Listener<>() {};
          }

          List<GrantedAuthority> authorities = new ArrayList<>();
          Object permisosClaim = claims.get("permisos");
          if (permisosClaim instanceof Iterable<?> permisos) {
            permisos.forEach(p -> authorities.add(new SimpleGrantedAuthority(String.valueOf(p))));
          }

          authentication = new UsernamePasswordAuthenticationToken(subject, null, authorities);
        } catch (JwtException | IllegalArgumentException e) {
          log.warn("Autenticación gRPC rechazada | metodo={} motivo=jwt_invalido mensaje={}", metodo, e.getMessage());
          call.close(Status.UNAUTHENTICATED.withDescription("Token JWT inválido en gRPC"), new Metadata());
          return new ServerCall.Listener<>() {};
        }

        ServerCall.Listener<ReqT> delegate = next.startCall(call, headers);

        return new ForwardingServerCallListener.SimpleForwardingServerCallListener<>(delegate) {
          @Override
          public void onHalfClose() {
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            try {
              super.onHalfClose();
            } finally {
              SecurityContextHolder.clearContext();
            }
          }
        };
      }
    };
  }
}