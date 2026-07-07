package ar.edu.utn.frba.ddsi.logistica.config.seeders;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Chofer;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.MedioContacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Direccion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.EntregaRepository;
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
  private final EntregaRepository entregaRepository;

  public LogisticaSeeder(EntregaRepository entregaRepository, CamionRepository camionRepository) {
    this.camionRepository = camionRepository;
    this.entregaRepository = entregaRepository;
  }

  @Override
  public void run(ApplicationArguments args) {
    log.info("Iniciando inyección de datos de prueba para Logística");

    cargarCamiones();
    cargarEntregas();

    log.info("Datos de prueba inyectados exitosamente");
  }

  private void cargarCamiones() {
    Chofer chofer1 = new Chofer("Carlos", "Gómez");
    Camion camionChico = new Camion(
        "AB123CD",
        new Medida(15.5, Unidad.METROS_CUBICOS),
        new Medida(2.1, Unidad.METROS),
        new Medida(3500000.0, Unidad.GRAMOS), // TODO: Cambiar a KG
        chofer1
    );

    Chofer chofer2 = new Chofer("Laura", "Martínez");
    Camion camionGrande = new Camion(
        "EF456GH",
        new Medida(45.0, Unidad.METROS_CUBICOS),
        new Medida(3.5, Unidad.METROS),
        new Medida(12000000.0, Unidad.GRAMOS),
        chofer2
    );

    this.camionRepository.save(camionGrande);
    this.camionRepository.save(camionChico);

    log.info("Camiones inyectados: {} y {}", camionChico.getPatente(), camionGrande.getPatente());
  }

  private void cargarEntregas() {
    Ubicacion ubiComedor = new Ubicacion(-34.5986, -58.4201);
    Direccion destComedor = new Direccion(ubiComedor, "Medrano", 951, "CABA", "Buenos Aires", "Argentina");

    Contacto donante = new Contacto("Juan Perez", new MedioContacto(TipoMedioContacto.CORREO, "juan.perez@gmail.com"));
    Contacto entidadComedor = new Contacto("Comedor Los Piletones", new MedioContacto(TipoMedioContacto.CORREO, "walterhugoelperro@gmail.com"));

    Donacion donacionLeche = new Donacion(
        1L, donante, entidadComedor,
        new Medida(1000.0, Unidad.GRAMOS),
        new Medida(0.002, Unidad.METROS_CUBICOS)
    );
    Donacion donacionSillas = new Donacion(
        2L, donante, entidadComedor,
        new Medida(1000.0, Unidad.GRAMOS),
        new Medida(0.00075, Unidad.METROS_CUBICOS)
    );

    Entrega entrega = new Entrega(
        destComedor,
        new Medida(2000.0, Unidad.GRAMOS),
        new Medida(0.00275, Unidad.METROS_CUBICOS)
    );

    entrega.agregarDonaciones(donacionLeche, donacionSillas);

    entrega.cambiarEstado(EstadoEntrega.ASIGNADA, "Asignación automática desde Seeder sincronizado");

    this.entregaRepository.save(entrega);
  }
}