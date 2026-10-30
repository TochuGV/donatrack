package ar.edu.utn.frba.ddsi.frontend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ar.edu.utn.frba.ddsi.common.dto.pageable.SliceResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.FotoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.DonacionRecibidaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResumenResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.frontend.web.publico.dto.DetalleEntregasMapaViewDTO;
import ar.edu.utn.frba.ddsi.frontend.web.publico.dto.EntidadMapaViewDTO;
import ar.edu.utn.frba.ddsi.frontend.web.publico.mappers.MapaEntidadesViewMapper;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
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
    this.mockMvc = MockMvcBuilders.webAppContextSetup(this.context).build();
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
}
