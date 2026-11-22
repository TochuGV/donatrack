package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.TipoDeProducto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Ubicacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:donaciones_ownership_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "eureka.client.enabled=false"
})
class DonacionRepositoryOwnershipTest {

  @Autowired
  private TestEntityManager entityManager;

  @Autowired
  private DonacionRepository donacionRepository;

  @Test
  void perteneceAEntidadDelUsuarioValidaOwnershipPorNecesidadAsignada() {
    Categoria categoria = entityManager.persist(new Categoria("Alimentos", TipoDeProducto.PERECIBLE));
    Subcategoria subcategoria = entityManager.persist(new Subcategoria("Arroz", categoria, Unidad.KILOGRAMOS));

    EntidadBeneficiaria entidadA = crearEntidad("Comedor A", 101L);
    EntidadBeneficiaria entidadB = crearEntidad("Comedor B", 202L);
    entityManager.persist(entidadA);
    entityManager.persist(entidadB);

    Necesidad necesidadA = entityManager.persist(
        new Necesidad(subcategoria, "Arroz para el comedor A", null, 10, entidadA));

    DonacionSegmentada donacionDeA = new DonacionSegmentada(List.of(), subcategoria, null);
    donacionDeA.asignarA(necesidadA);
    entityManager.persist(donacionDeA);

    DonacionSegmentada donacionSinAsignar = new DonacionSegmentada(List.of(), subcategoria, null);
    entityManager.persist(donacionSinAsignar);

    entityManager.flush();
    entityManager.clear();

    assertTrue(donacionRepository.perteneceAEntidadDelUsuario(donacionDeA.getId(), 101L));
    assertFalse(donacionRepository.perteneceAEntidadDelUsuario(donacionDeA.getId(), 202L));
    assertFalse(donacionRepository.perteneceAEntidadDelUsuario(donacionSinAsignar.getId(), 101L));
    assertFalse(donacionRepository.perteneceAEntidadDelUsuario(99999L, 101L));
  }

  private EntidadBeneficiaria crearEntidad(String razonSocial, Long usuarioId) {
    Direccion direccion = new Direccion(
        new Ubicacion(-34.6037, -58.3816), "Av. Rivadavia", 1234, "CABA", "Buenos Aires", "Argentina");
    EntidadBeneficiaria entidad = new EntidadBeneficiaria(
        razonSocial, "Descripción de prueba", direccion, "1122334455",
        new Foto("/images/cards/hogar.jpeg", "Frente"), List.of());
    entidad.vincularUsuario(usuarioId);
    return entidad;
  }
}
