package ar.edu.utn.frba.ddsi.frontend;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
  }
}
