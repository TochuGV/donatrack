package ar.edu.utn.frba.ddsi.frontend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.edu.utn.frba.ddsi.common.dto.pageable.SliceResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.FotoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.DonacionRecibidaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResumenResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.frontend.dto.UsuarioSesionDTO;
import ar.edu.utn.frba.ddsi.frontend.web.publico.dto.DetalleEntregasMapaViewDTO;
import ar.edu.utn.frba.ddsi.frontend.web.publico.dto.EntidadMapaViewDTO;
import ar.edu.utn.frba.ddsi.frontend.web.publico.mappers.MapaEntidadesViewMapper;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
public class FrontendServiceApplicationTests {

  @Autowired
  private WebApplicationContext context;

  @Autowired
  private MapaEntidadesViewMapper mapaEntidadesViewMapper;

  private MockMvc mockMvc;

  @BeforeEach
  void setup() {
    this.mockMvc = MockMvcBuilders.webAppContextSetup(this.context)
        .addFilters(this.context.getBean("springSecurityFilterChain", jakarta.servlet.Filter.class))
        .build();
  }

  @Test
  void testLandingNavRenderActivo() throws Exception {
    MvcResult result = mockMvc.perform(get("/"))
        .andExpect(status().isOk())
        .andReturn();

    String html = result.getResponse().getContentAsString();
    assertTrue(html.contains("<a href=\"/\"\r\n             aria-current=\"page\" class=\"active\">") ||
               html.contains("<a href=\"/\"\n             aria-current=\"page\" class=\"active\">"),
        "El enlace Inicio debe tener aria-current=\"page\" y clase active en la landing");
  }

  @Test
  void testMapaNavRenderActivo() throws Exception {
    MvcResult result = mockMvc.perform(get("/mapa-entidades"))
        .andExpect(status().isOk())
        .andReturn();

    String html = result.getResponse().getContentAsString();
    assertTrue(html.contains("<a href=\"/mapa-entidades\"\r\n             aria-current=\"page\" class=\"active\">") ||
               html.contains("<a href=\"/mapa-entidades\"\n             aria-current=\"page\" class=\"active\">"),
        "El enlace Mapa de entidades debe tener aria-current=\"page\" y clase active en /mapa-entidades");
    assertTrue(html.contains("id=\"mapa-leaflet\""),
        "La vista mapa-entidades debe renderizar el contenedor del mapa Leaflet");
    assertTrue(html.contains("Aún no tiene donaciones entregadas. ¡Donando podés ser el primero!"),
        "La vista mapa-entidades debe incluir el mensaje de empty state transparente");
  }

  @Test
  void testMapaEntregasSeparadoIntacto() throws Exception {
    MvcResult result = mockMvc.perform(get("/mapa-entregas"))
        .andExpect(status().isOk())
        .andReturn();

    String html = result.getResponse().getContentAsString();
    assertTrue(html.contains("Mapa de Entidades Beneficiarias"),
        "La vista /mapa-entregas debe seguir renderizando su plantilla original separada");
  }

  @Test
  void testMapaEntidadesViewMapper() {
    EntidadBeneficiariaResumenResponse resumen = new EntidadBeneficiariaResumenResponse(
        10L,
        "Comedor Los Piletones",
        new DireccionDTO("Plumerillo", 3995, "Villa Soldati", "CABA", "Argentina"),
        new UbicacionDTO(-34.6645, -58.4421)
    );

    EntidadMapaViewDTO viewEntidad = mapaEntidadesViewMapper.toEntidadViewDTO(resumen);
    assertEquals(10L, viewEntidad.id());
    assertEquals("Comedor Los Piletones", viewEntidad.nombre());
    assertEquals("Plumerillo 3995, Villa Soldati, CABA", viewEntidad.direccion());
    assertEquals("Villa Soldati", viewEntidad.localidad());
    assertEquals(-34.6645, viewEntidad.lat());
    assertEquals(-58.4421, viewEntidad.lng());

    DonacionRecibidaResponse item1 = new DonacionRecibidaResponse(
        1L, "ALIMENTOS", "PERECIBLE", "Arroz", 20, "KILOGRAMOS",
        LocalDate.of(2026, 10, 12), new FotoDTO("arroz.jpg", "http://localhost:8083/uploads/arroz.jpg")
    );
    DonacionRecibidaResponse item2 = new DonacionRecibidaResponse(
        2L, "MUEBLES", "NO_PERECIBLE", "Sillas", 6, "UNIDADES",
        LocalDate.of(2026, 10, 5), null
    );

    SliceResponse<DonacionRecibidaResponse> slice = new SliceResponse<>(
        List.of(item1, item2), 0, 5, true, true, false
    );

    DetalleEntregasMapaViewDTO detalle = mapaEntidadesViewMapper.toDetalleEntregasViewDTO(slice);
    assertTrue(detalle.hayMas());
    assertEquals(2, detalle.entregas().size());
    assertEquals("20 kg de arroz", detalle.entregas().get(0).descripcion());
    assertEquals("2026-10-12", detalle.entregas().get(0).fecha());
    assertEquals("6 sillas", detalle.entregas().get(1).descripcion());
    assertEquals("2026-10-05", detalle.entregas().get(1).fecha());
  }

  @Test
  void test401EndpointReturnsUnauthorizedStatus() throws Exception {
    mockMvc.perform(get("/401"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void testUnauthenticatedRequestRedirectsToLogin() throws Exception {
    mockMvc.perform(get("/donantes/dashboard"))
        .andExpect(status().is3xxRedirection());
  }

  @Test
  void testLandingNavAnonimoMuestraIniciarSesion() throws Exception {
    MvcResult result = mockMvc.perform(get("/"))
        .andExpect(status().isOk())
        .andReturn();

    String html = result.getResponse().getContentAsString();
    assertTrue(html.contains("nav-btn--login"), "La navbar anónima en la landing debe mostrar el botón de iniciar sesión");
    assertTrue(html.contains("Iniciar sesión"), "El texto del botón debe ser 'Iniciar sesión'");
    assertFalse(html.contains("profile-menu-trigger"), "La navbar anónima no debe mostrar el menú de perfil");
  }

  @Test
  void testLoginNavNoMuestraBotonIniciarSesion() throws Exception {
    MvcResult result = mockMvc.perform(get("/login"))
        .andExpect(status().isOk())
        .andReturn();

    String html = result.getResponse().getContentAsString();
    assertFalse(html.contains("nav-btn--login"), "En la vista de login la navbar no debe mostrar el botón de iniciar sesión");
    assertFalse(html.contains("profile-menu-trigger"), "En login anónimo no debe mostrar el menú de perfil");
  }

  @Test
  void testLandingNavAutenticadoDonanteMuestraPerfilYVolverAlDashboard() throws Exception {
    UsuarioSesionDTO mockDonante = UsuarioSesionDTO.mockDonante();
    SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
    Authentication auth = new UsernamePasswordAuthenticationToken(
        mockDonante.username(), "password", List.of(new SimpleGrantedAuthority("ROLE_DONANTE")));
    securityContext.setAuthentication(auth);

    MvcResult result = mockMvc.perform(get("/")
        .sessionAttr(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, securityContext)
        .sessionAttr("usuario", mockDonante))
        .andExpect(status().isOk())
        .andReturn();

    String html = result.getResponse().getContentAsString();
    assertFalse(html.contains("nav-btn--login"), "La landing para usuario autenticado no debe mostrar el botón de iniciar sesión");
    assertTrue(html.contains("profile-menu-trigger"), "Debe mostrar el trigger del menú de perfil");
    assertTrue(html.contains("JP"), "Debe mostrar las iniciales del donante (JP)");
    assertTrue(html.contains("Ir al panel"), "El dropdown debe contener la opción 'Ir al panel'");
    assertTrue(html.contains("Mi perfil"), "El dropdown debe contener la opción 'Mi perfil'");
    assertTrue(html.contains("/donantes/perfil"), "Debe enlazar al perfil del donante");
    assertTrue(html.contains("/donantes/dashboard"), "Debe enlazar al dashboard del donante");
    assertTrue(html.contains("/donantes/notificaciones"), "Debe enlazar a las notificaciones del donante");
    assertTrue(html.contains("aria-controls=\"public-nav-menu\""), "El botón hamburguesa debe controlar el menú público");
  }

  @Test
  void testLandingNavAutenticadoAdminMuestraIrAlPanelAdmin() throws Exception {
    UsuarioSesionDTO mockAdmin = UsuarioSesionDTO.mockAdmin();
    SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
    Authentication auth = new UsernamePasswordAuthenticationToken(
        mockAdmin.username(), "password", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
    securityContext.setAuthentication(auth);

    MvcResult result = mockMvc.perform(get("/")
        .sessionAttr(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, securityContext)
        .sessionAttr("usuario", mockAdmin))
        .andExpect(status().isOk())
        .andReturn();

    String html = result.getResponse().getContentAsString();
    assertFalse(html.contains("nav-btn--login"), "La landing para admin no debe mostrar el botón de iniciar sesión");
    assertTrue(html.contains("profile-menu-trigger"), "Debe mostrar el trigger del menú de perfil");
    assertTrue(html.contains("Ir al panel"), "El dropdown debe contener 'Ir al panel'");
    assertFalse(html.contains("Mi perfil"), "El dropdown de admin no debe mostrar la opción 'Mi perfil'");
    assertFalse(html.contains("/donantes/perfil"), "El dropdown de admin no debe enlazar a /donantes/perfil");
    assertTrue(html.contains("/admin/historial-donaciones"), "Debe enlazar al panel de administración");
    assertTrue(html.contains("/admin/notificaciones"), "Debe enlazar a las notificaciones de administración");
  }

  @Test
  void testRutaInexistenteMuestra404DonaTrackEnLugarDeWhitelabel() throws Exception {
    UsuarioSesionDTO mockDonante = UsuarioSesionDTO.mockDonante();
    SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
    Authentication auth = new UsernamePasswordAuthenticationToken(
        mockDonante.username(), "password", List.of(new SimpleGrantedAuthority("ROLE_DONANTE")));
    securityContext.setAuthentication(auth);

    MvcResult result = mockMvc.perform(get("/donantes")
        .sessionAttr(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, securityContext)
        .sessionAttr("usuario", mockDonante))
        .andExpect(status().isNotFound())
        .andReturn();

    String html = result.getResponse().getContentAsString();
    assertFalse(html.contains("Whitelabel Error Page"), "No debe mostrar la página de error Whitelabel de Spring Boot");
    assertTrue(html.contains("Página no encontrada"), "Debe mostrar el título de la página 404 estandarizada de DonaTrack");
    assertTrue(html.contains("Volver al inicio") || html.contains("Volver al Inicio"), "Debe ofrecer el botón de retorno");
  }

  @Test
  void testEntidadesBeneficiariasRenderizaParaDonante() throws Exception {
    UsuarioSesionDTO mockDonante = UsuarioSesionDTO.mockDonante();
    SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
    Authentication auth = new UsernamePasswordAuthenticationToken(
        mockDonante.username(), "password", List.of(new SimpleGrantedAuthority("ROLE_DONANTE")));
    securityContext.setAuthentication(auth);

    MvcResult result = mockMvc.perform(get("/donantes/entidades")
        .sessionAttr(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, securityContext)
        .sessionAttr("usuario", mockDonante))
        .andExpect(status().isOk())
        .andReturn();

    String html = result.getResponse().getContentAsString();
    assertFalse(html.isBlank(), "La respuesta no debe estar en blanco");
    assertTrue(html.contains("Entidades Beneficiarias"), "Debe renderizar el título de la página");
    assertTrue(html.contains("buscar-entidad"), "Debe renderizar el buscador");
  }
}