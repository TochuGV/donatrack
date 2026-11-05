package ar.edu.utn.frba.ddsi.frontend;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@ActiveProfiles("test")
public class ComponentAriaTests {

  @Autowired
  private WebApplicationContext context;

  private MockMvc mockMvc;

  @BeforeEach
  void setup() {
    this.mockMvc = MockMvcBuilders.webAppContextSetup(this.context).build();
  }

  @Test
  @DisplayName("La galería /dev/components se renderiza correctamente con código 200 en perfil test")
  void testDevComponentsLoadsSuccessfully() throws Exception {
    MvcResult result = mockMvc.perform(get("/dev/components"))
        .andExpect(status().isOk())
        .andReturn();

    Document doc = Jsoup.parse(result.getResponse().getContentAsString());
    assertNotNull(doc);
    assertEquals("Galería de Componentes Estandarizados", doc.title());
  }

  @Test
  @DisplayName("pageHeader renderiza h1, descripción condicional y slot de acciones")
  void testPageHeaderRender() throws Exception {
    MvcResult result = mockMvc.perform(get("/dev/components"))
        .andExpect(status().isOk())
        .andReturn();

    Document doc = Jsoup.parse(result.getResponse().getContentAsString());
    Element header = doc.selectFirst("header.page-header");
    assertNotNull(header, "page-header debe existir");

    Element title = header.selectFirst(".page-header__title");
    assertNotNull(title);
    assertEquals("Galería de Componentes Estandarizados", title.text());

    Element desc = header.selectFirst(".page-header__description");
    assertNotNull(desc);
    assertTrue(desc.text().contains("Entorno aislado"));

    Element actions = header.selectFirst(".page-header__actions");
    assertNotNull(actions);
    assertTrue(actions.html().contains("Nuevo Registro"));
  }

  @Test
  @DisplayName("searchBar utiliza <search> sin role=\"search\" redundante y tiene región live separada")
  void testSearchBarAccessibility() throws Exception {
    MvcResult result = mockMvc.perform(get("/dev/components"))
        .andExpect(status().isOk())
        .andReturn();

    Document doc = Jsoup.parse(result.getResponse().getContentAsString());
    Element search = doc.selectFirst("search.search-bar");
    assertNotNull(search, "<search> debe existir");
    assertFalse(search.hasAttr("role"), "<search> no debe tener role='search' redundante");

    Element input = search.selectFirst("input[type=search]");
    assertNotNull(input);
    assertEquals("galeria-search", input.id());

    Element label = search.selectFirst("label[for=galeria-search]");
    assertNotNull(label);
    assertTrue(label.hasClass("visually-hidden"));

    Element statusRegion = search.selectFirst("#galeria-search-status");
    assertNotNull(statusRegion, "Debe existir región live separada con id derivado");
    assertEquals("status", statusRegion.attr("role"));
    assertEquals("polite", statusRegion.attr("aria-live"));
    assertEquals("true", statusRegion.attr("aria-atomic"));

    Element clearBtn = search.selectFirst(".search-bar__clear-btn");
    assertNotNull(clearBtn);
    assertTrue(clearBtn.hasAttr("hidden"));
    assertEquals("Limpiar búsqueda", clearBtn.attr("aria-label"));
  }

  @Test
  @DisplayName("tableContainer provee data-table-scroll-label y envuelve la tabla")
  void testTableContainerAccessibility() throws Exception {
    MvcResult result = mockMvc.perform(get("/dev/components"))
        .andExpect(status().isOk())
        .andReturn();

    Document doc = Jsoup.parse(result.getResponse().getContentAsString());
    Element container = doc.selectFirst(".table-responsive");
    assertNotNull(container);
    assertEquals("Tabla de ejemplo de inventario", container.attr("data-table-scroll-label"));

    Element table = container.selectFirst("table#tabla-ejemplo");
    assertNotNull(table);
  }

  @Test
  @DisplayName("emptyState no tiene role=\"status\" fijo, oculta el SVG y usa th:href a sprite")
  void testEmptyStateAccessibility() throws Exception {
    MvcResult result = mockMvc.perform(get("/dev/components"))
        .andExpect(status().isOk())
        .andReturn();

    Document doc = Jsoup.parse(result.getResponse().getContentAsString());
    Element emptyState = doc.selectFirst(".empty-state");
    assertNotNull(emptyState);
    assertFalse(emptyState.hasAttr("role"), "emptyState no debe tener role fijo");

    Element iconWrapper = emptyState.selectFirst(".empty-state__icon-wrapper");
    assertNotNull(iconWrapper);
    assertEquals("true", iconWrapper.attr("aria-hidden"));

    Element useTag = iconWrapper.selectFirst("use");
    assertNotNull(useTag);
    String href = useTag.hasAttr("href") ? useTag.attr("href") : useTag.attr("xlink:href");
    assertTrue(href.contains("/images/icons/sprite.svg#inbox"), "Debe apuntar a sprite.svg#inbox: " + href);

    Element title = emptyState.selectFirst(".empty-state__title");
    assertNotNull(title);
    assertEquals("No se encontraron registros", title.text());
  }

  @Test
  @DisplayName("dialog nativo utiliza <dialog>, aria-labelledby hacia título y botón data-dialog-close")
  void testNativeDialogAccessibility() throws Exception {
    MvcResult result = mockMvc.perform(get("/dev/components"))
        .andExpect(status().isOk())
        .andReturn();

    Document doc = Jsoup.parse(result.getResponse().getContentAsString());
    Element dialog = doc.selectFirst("dialog#dialog-demo");
    assertNotNull(dialog, "<dialog> nativo debe existir con id dialog-demo");
    assertEquals("dialog-demo-title", dialog.attr("aria-labelledby"));
    assertEquals("any", dialog.attr("closedby"));

    Element title = dialog.selectFirst("#dialog-demo-title");
    assertNotNull(title);
    assertEquals("Confirmar Operación", title.text());

    Element closeBtn = dialog.selectFirst("button.app-dialog__close-btn");
    assertNotNull(closeBtn);
    assertTrue(closeBtn.hasAttr("data-dialog-close"));
    assertEquals("Cerrar diálogo", closeBtn.attr("aria-label"));

    Element footer = dialog.selectFirst(".app-dialog__footer");
    assertNotNull(footer);
    assertTrue(footer.html().contains("Cancelar"));
  }
}
