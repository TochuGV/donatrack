package ar.edu.utn.frba.ddsi.logistica.config.seeders;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Chofer;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import dev.morphia.Datastore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class LogisticaSeeder implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(LogisticaSeeder.class);

  private final CamionRepository camionRepository;
  private final Datastore datastore;

  public LogisticaSeeder(CamionRepository camionRepository, Datastore datastore) {
    this.camionRepository = camionRepository;
    this.datastore = datastore;
  }

  @Override
  public void run(ApplicationArguments args) {
    log.info("Iniciando inyección de datos de prueba para Logística");
    this.datastore.getDatabase().drop();
    log.debug("Iniciando inyección de datos de prueba para Logística");
    cargarCamiones();
    log.info("Datos de prueba inyectados exitosamente");
  }

  private void cargarCamiones() {
    Chofer chofer1 = new Chofer("Carlos", "Gómez");
    Camion camionChico = new Camion(
        "AB123CD",
        new Medida(15.5, Unidad.METROS_CUBICOS),
        new Medida(2.1, Unidad.METROS),
        new Medida(3500.0, Unidad.KILOGRAMOS),
        chofer1
    );

    Chofer chofer2 = new Chofer("Laura", "Martínez");
    Camion camionGrande = new Camion(
        "EF456GH",
        new Medida(45.0, Unidad.METROS_CUBICOS),
        new Medida(3.5, Unidad.METROS),
        new Medida(12000.0, Unidad.KILOGRAMOS),
        chofer2
    );

    this.camionRepository.save(camionGrande);
    this.camionRepository.save(camionChico);

    log.info("Camiones inyectados: {} y {}", camionChico.getPatente(), camionGrande.getPatente());
  }
}