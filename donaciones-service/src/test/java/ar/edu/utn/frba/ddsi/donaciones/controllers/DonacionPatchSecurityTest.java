package ar.edu.utn.frba.ddsi.donaciones.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.edu.utn.frba.ddsi.donaciones.config.SecurityConfig;
import ar.edu.utn.frba.ddsi.donaciones.controllers.advice.GlobalExceptionHandler;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.LoteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.AuthorizationUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = DonacionController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, DonacionPatchSecurityTest.AuthorizationTestConfig.class})
@TestPropertySource(properties = {
    "jwt.secret=clave-secreta-de-pruebas-para-jwt-con-mas-de-32-bytes-123456"
})
class DonacionPatchSecurityTest {

  @TestConfiguration
  static class AuthorizationTestConfig {
    @Bean("authorizationUtil")
    AuthorizationUtil authorizationUtil(
        PersonaHumanaRepository personaHumanaRepository,
        PersonaJuridicaRepository personaJuridicaRepository,
        EntidadBeneficiariaRepository entidadBeneficiariaRepository,
        DonacionRepository donacionRepository) {
      return new AuthorizationUtil(
          personaHumanaRepository,
          personaJuridicaRepository,
          entidadBeneficiariaRepository,
          donacionRepository);
    }
  }

  private static final String JWT_SECRET = "clave-secreta-de-pruebas-para-jwt-con-mas-de-32-bytes-123456";
  private static final Long DONACION_ID = 42L;
  private static final Long USUARIO_ENTIDAD_DUENA = 101L;
  private static final Long USUARIO_ENTIDAD_AJENA = 202L;
  private static final Long USUARIO_DONANTE = 303L;
  private static final Long USUARIO_ADMIN = 1L;

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private DonacionService donacionService;

  @MockitoBean
  private LoteService loteService;

  @MockitoBean
  private DonacionRepository donacionRepository;

  @MockitoBean
  private EntidadBeneficiariaRepository entidadBeneficiariaRepository;

  @MockitoBean
  private PersonaHumanaRepository personaHumanaRepository;

  @MockitoBean
  private PersonaJuridicaRepository personaJuridicaRepository;

  @BeforeEach
  void setUp() {
    when(donacionRepository.perteneceAEntidadDelUsuario(DONACION_ID, USUARIO_ENTIDAD_DUENA)).thenReturn(true);
    when(donacionRepository.perteneceAEntidadDelUsuario(DONACION_ID, USUARIO_ENTIDAD_AJENA)).thenReturn(false);
    when(donacionService.updateById(eq(DONACION_ID), any(DonacionUpdateRequest.class)))
        .thenReturn(new DonacionResponse(DONACION_ID, null, null, null, null, null, null, null, null, null, null, null, null));
  }

  private String generarTokenUsuario(Long userId, String rol, List<String> permisos) {
    return Jwts.builder()
        .setSubject("user-" + userId)
        .claim("userId", userId)
        .claim("rol", rol)
        .claim("permisos", permisos)
        .claim("type", "access")
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + 60_000))
        .signWith(Keys.hmacShaKeyFor(JWT_SECRET.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
        .compact();
  }

  @Test
  void sinTokenDevuelve401() throws Exception {
    mockMvc.perform(patch("/donaciones/{id}", DONACION_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"urlFoto\":\"entregas/foto-1.jpg\"}"))
        .andExpect(status().isUnauthorized());

    verify(donacionService, never()).updateById(any(), any());
  }

  @Test
  void entidadDuenaConSoloUrlFotoDevuelve200() throws Exception {
    String token = generarTokenUsuario(USUARIO_ENTIDAD_DUENA, "ENTIDAD_BENEFICIARIA", List.of("CONFIRMAR_ENTREGA", "VER_DONACION"));

    mockMvc.perform(patch("/donaciones/{id}", DONACION_ID)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"urlFoto\":\"entregas/foto-1.jpg\"}"))
        .andExpect(status().isOk());

    verify(donacionService).updateById(eq(DONACION_ID), any(DonacionUpdateRequest.class));
  }

  @Test
  void entidadDuenaConMotivoDevuelve403() throws Exception {
    String token = generarTokenUsuario(USUARIO_ENTIDAD_DUENA, "ENTIDAD_BENEFICIARIA", List.of("CONFIRMAR_ENTREGA", "VER_DONACION"));

    mockMvc.perform(patch("/donaciones/{id}", DONACION_ID)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"urlFoto\":\"entregas/foto-1.jpg\",\"motivo\":\"no permitido\"}"))
        .andExpect(status().isForbidden());

    verify(donacionService, never()).updateById(any(), any());
  }

  @Test
  void entidadDuenaConNuevoEstadoDevuelve403() throws Exception {
    String token = generarTokenUsuario(USUARIO_ENTIDAD_DUENA, "ENTIDAD_BENEFICIARIA", List.of("CONFIRMAR_ENTREGA", "VER_DONACION"));

    mockMvc.perform(patch("/donaciones/{id}", DONACION_ID)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"nuevoEstado\":\"ENTREGADA\",\"motivo\":\"intento\"}"))
        .andExpect(status().isForbidden());

    verify(donacionService, never()).updateById(any(), any());
  }

  @Test
  void entidadAjenaConUrlFotoDevuelve403() throws Exception {
    String token = generarTokenUsuario(USUARIO_ENTIDAD_AJENA, "ENTIDAD_BENEFICIARIA", List.of("CONFIRMAR_ENTREGA", "VER_DONACION"));

    mockMvc.perform(patch("/donaciones/{id}", DONACION_ID)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"urlFoto\":\"entregas/foto-ajena.jpg\"}"))
        .andExpect(status().isForbidden());

    verify(donacionService, never()).updateById(any(), any());
  }

  @Test
  void donanteConUrlFotoDevuelve403() throws Exception {
    String token = generarTokenUsuario(USUARIO_DONANTE, "DONANTE", List.of("EDITAR_DONACION", "VER_DONACION"));

    mockMvc.perform(patch("/donaciones/{id}", DONACION_ID)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"urlFoto\":\"entregas/foto-donante.jpg\"}"))
        .andExpect(status().isForbidden());

    verify(donacionService, never()).updateById(any(), any());
  }

  @Test
  void adminConNuevoEstadoDevuelve200() throws Exception {
    String token = generarTokenUsuario(USUARIO_ADMIN, "ADMIN", List.of("EDITAR_DONACION", "VER_DONACION"));

    mockMvc.perform(patch("/donaciones/{id}", DONACION_ID)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"nuevoEstado\":\"ENTREGADA\",\"motivo\":\"Confirmación administrativa\"}"))
        .andExpect(status().isOk());

    verify(donacionService).updateById(eq(DONACION_ID), any(DonacionUpdateRequest.class));
  }
}
