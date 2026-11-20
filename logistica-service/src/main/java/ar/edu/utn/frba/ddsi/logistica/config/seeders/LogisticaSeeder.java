package ar.edu.utn.frba.ddsi.logistica.config.seeders;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Chofer;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import dev.morphia.Datastore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Order(1)
public class LogisticaSeeder implements ApplicationRunner {

  private final CamionRepository camionRepository;
  private final Datastore datastore;

  public LogisticaSeeder(CamionRepository camionRepository, Datastore datastore) {
    this.camionRepository = camionRepository;
    this.datastore = datastore;
  }

  @Override
  public void run(ApplicationArguments args) {
    log.info("Inicializando datos de prueba en MongoDB de logística");
    this.datastore.getDatabase().drop();
    cargarCamiones();
    log.info("Datos iniciales de logística cargados");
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

    log.info("Camiones iniciales cargados | cantidad=2 patentes={},{}", camionChico.getPatente(), camionGrande.getPatente());
  }
}