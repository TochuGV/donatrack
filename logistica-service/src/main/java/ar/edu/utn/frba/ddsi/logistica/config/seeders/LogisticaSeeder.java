package ar.edu.utn.frba.ddsi.logistica.config.seeders;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Chofer;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class LogisticaSeeder implements ApplicationRunner {

  private final CamionRepository camionRepository;

  @Override
  public void run(@NonNull ApplicationArguments args) {
    if (this.camionRepository.existsByPatente("AB123CD")) {
      log.info("Carga inicial de logística omitida | motivo=ya_existen");
      return;
    }

    log.info("Inicializando flota de camiones disponibles en MongoDB de logística");
    cargarFlota();
    log.info("Datos iniciales de logística cargados con éxito");
  }

  private void cargarFlota() {
    Camion camionChico = new Camion(
        "AB123CD",
        new Medida(15.5, Unidad.METROS_CUBICOS),
        new Medida(2.1, Unidad.METROS),
        new Medida(3500.0, Unidad.KILOGRAMOS),
        new Chofer("Carlos", "Gómez")
    );

    Camion camionGrande = new Camion(
        "EF456GH",
        new Medida(45.0, Unidad.METROS_CUBICOS),
        new Medida(3.5, Unidad.METROS),
        new Medida(12000.0, Unidad.KILOGRAMOS),
        new Chofer("Laura", "Martínez")
    );

    Camion camionMediano = new Camion(
        "IJ789KL",
        new Medida(28.0, Unidad.METROS_CUBICOS),
        new Medida(2.7, Unidad.METROS),
        new Medida(7500.0, Unidad.KILOGRAMOS),
        new Chofer("Martín", "Ríos")
    );

    this.camionRepository.save(camionChico);
    this.camionRepository.save(camionGrande);
    this.camionRepository.save(camionMediano);

    log.info("Camiones iniciales cargados | cantidad=3 disponibles=3 enRuta=0 patentes=AB123CD,EF456GH,IJ789KL");
  }
}
