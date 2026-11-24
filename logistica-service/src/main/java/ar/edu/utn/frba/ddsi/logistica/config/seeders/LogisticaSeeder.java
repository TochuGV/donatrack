package ar.edu.utn.frba.ddsi.logistica.config.seeders;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Chofer;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.MedioContacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.TipoContacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Foto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Direccion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.viaje.Viaje;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.ViajeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class LogisticaSeeder implements ApplicationRunner {

  private final CamionRepository camionRepository;
  private final EntregaRepository entregaRepository;
  private final RutaRepository rutaRepository;
  private final ViajeRepository viajeRepository;

  @Override
  public void run(@NonNull ApplicationArguments args) {
    if (this.camionRepository.existsByPatente("AB123CD")) {
      log.info("Carga inicial de logística omitida | motivo=ya_existen");
      return;
    }

    log.info("Inicializando flota de camiones y ruta activa de demostración en MongoDB de logística");
    Camion camionEnRuta = cargarFlota();
    cargarRutaYViajeActivo(camionEnRuta);
    log.info("Datos iniciales de logística cargados con éxito");
  }

  private Camion cargarFlota() {
    // 2 camiones disponibles para planificar en vivo en Flujo 5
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

    // 1 camión mediano ya en ruta para independencia de Flujo 6 y Flujo de Error 3
    Camion camionMediano = new Camion(
        "IJ789KL",
        new Medida(28.0, Unidad.METROS_CUBICOS),
        new Medida(2.7, Unidad.METROS),
        new Medida(7500.0, Unidad.KILOGRAMOS),
        new Chofer("Martín", "Ríos")
    );
    camionMediano.asignarRuta();

    this.camionRepository.save(camionChico);
    this.camionRepository.save(camionGrande);
    Camion camionMedianoGuardado = this.camionRepository.save(camionMediano);

    log.info("Camiones iniciales cargados | cantidad=3 disponibles=2 enRuta=1 patentes=AB123CD,EF456GH,IJ789KL");
    return camionMedianoGuardado;
  }

  /**
   * Precarga una ruta EN_PROCESO con un Viaje activo y 2 entregas EN_TRASLADO sincronizadas
   * con los IDs determinísticos 1L y 2L sembrados primero en DonacionEntidadSeeder:
   * - Entrega 1 (Donación #2, ph5 -> eb4 Merendero El Progreso): protagonista de Flujo de Error 3 (no recibida).
   * - Entrega 2 (Donación #1, ph2 -> eb2 Comedor San Cayetano): protagonista de Flujo 6 (recepción + foto) y Flujo 8 (ascenso ph2).
   */
  private void cargarRutaYViajeActivo(Camion camionEnRuta) {
    // Parada 1 (Flores): Donación #2 — Nicolás Romero (ph5, id=5) -> Merendero El Progreso (eb4, id=4)
    Contacto donantePh5 = new Contacto(
        TipoContacto.DONANTE_HUMANO, 5L, "Nicolás Romero",
        new MedioContacto(TipoMedioContacto.CORREO, "nicolas.romero@gmail.com")
    );
    Contacto entidadEb4 = new Contacto(
        TipoContacto.ENTIDAD_BENEFICIARIA, 4L, "Merendero El Progreso",
        new MedioContacto(TipoMedioContacto.CORREO, "merenderoprogreso@gmail.com")
    );
    Donacion donacionError3 = new Donacion(
        2L, donantePh5, entidadEb4, 4L,
        new Medida(12.0, Unidad.KILOGRAMOS),
        new Medida(0.10, Unidad.METROS_CUBICOS)
    );
    donacionError3.setIdDonanteHumano(5L);
    donacionError3.setFoto(new Foto("/images/bienes/zapatillas-calzado.webp", "Pares de zapatillas infantiles nuevas para entrega"));

    Direccion dirEb4 = new Direccion(
        new Ubicacion(-34.6295, -58.4632), "Av. Rivadavia", 6850, "CABA", "Buenos Aires", "Argentina"
    );
    Entrega entregaEb4 = new Entrega(
        dirEb4,
        new Medida(12.0, Unidad.KILOGRAMOS),
        new Medida(0.10, Unidad.METROS_CUBICOS)
    );
    entregaEb4.agregarDonaciones(donacionError3);
    entregaEb4.cambiarEstado(EstadoEntrega.ASIGNADA, "Asignada al camión IJ789KL");
    entregaEb4.cambiarEstado(EstadoEntrega.EN_TRASLADO, "Camión IJ789KL en viaje hacia Merendero El Progreso");
    Entrega entregaEb4Guardada = this.entregaRepository.save(entregaEb4);

    // Parada 2 (Liniers): Donación #1 — Lucía Fernández (ph2, id=2) -> Comedor San Cayetano (eb2, id=2)
    Contacto donantePh2 = new Contacto(
        TipoContacto.DONANTE_HUMANO, 2L, "Lucía Fernández",
        new MedioContacto(TipoMedioContacto.CORREO, "lucia.fernandez@gmail.com")
    );
    Contacto entidadEb2 = new Contacto(
        TipoContacto.ENTIDAD_BENEFICIARIA, 2L, "Comedor San Cayetano",
        new MedioContacto(TipoMedioContacto.CORREO, "comedorsancayetano@gmail.com")
    );
    Donacion donacionFlujo6 = new Donacion(
        1L, donantePh2, entidadEb2, 2L,
        new Medida(40.0, Unidad.KILOGRAMOS),
        new Medida(0.08, Unidad.METROS_CUBICOS)
    );
    donacionFlujo6.setIdDonanteHumano(2L);
    donacionFlujo6.setFoto(new Foto("/images/bienes/leche-larga-vida.webp", "Packs de leche larga vida listos para despacho"));

    Direccion dirEb2 = new Direccion(
        new Ubicacion(-34.6379, -58.5281), "Cuzco", 150, "CABA", "Buenos Aires", "Argentina"
    );
    Entrega entregaEb2 = new Entrega(
        dirEb2,
        new Medida(40.0, Unidad.KILOGRAMOS),
        new Medida(0.08, Unidad.METROS_CUBICOS)
    );
    entregaEb2.agregarDonaciones(donacionFlujo6);
    entregaEb2.cambiarEstado(EstadoEntrega.ASIGNADA, "Asignada al camión IJ789KL");
    entregaEb2.cambiarEstado(EstadoEntrega.EN_TRASLADO, "Camión IJ789KL en viaje hacia Comedor San Cayetano");
    Entrega entregaEb2Guardada = this.entregaRepository.save(entregaEb2);

    LocalDateTime ahora = LocalDateTime.now();
    Parada parada1 = new Parada(1, ahora.plusMinutes(18), entregaEb4Guardada);
    Parada parada2 = new Parada(2, ahora.plusMinutes(42), entregaEb2Guardada);

    Ruta rutaActiva = new Ruta(
        List.of(parada1, parada2),
        camionEnRuta,
        new Medida(14800.0, Unidad.METROS),
        45,
        ahora.minusMinutes(15),
        ahora.plusMinutes(45),
        null
    );
    rutaActiva.cambiarEstado(EstadoRuta.EN_PROCESO);
    Ruta rutaGuardada = this.rutaRepository.save(rutaActiva);

    // Posición intermedia en Caballito (entre UTN Medrano y la primera parada en Flores)
    Viaje viajeActivo = new Viaje(rutaGuardada, new Ubicacion(-34.6140, -58.4415));
    this.viajeRepository.save(viajeActivo);

    log.info("Ruta activa y viaje inicializados | patente={} paradas=2 donacionesIds=[2,1]", camionEnRuta.getPatente());
  }
}
