package ar.edu.utn.frba.ddsi.donaciones.config.seeders;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.EstadoDeUso;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Ubicacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.Documento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.LoteDeDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Segmentador;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.Genero;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.Rubro;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.TipoPersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.LoteRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.SubcategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@Order(2)
@RequiredArgsConstructor
public class DonacionEntidadSeeder implements ApplicationRunner {
  private final PersonaHumanaRepository personaHumanaRepository;
  private final PersonaJuridicaRepository personaJuridicaRepository;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final NecesidadRepository necesidadRepository;
  private final LoteRepository loteRepository;
  private final DonacionRepository donacionSegmentadaRepository;
  private final SubcategoriaRepository subcategoriaRepository;
  private final Segmentador segmentador;

  private record DatosHumano(String nombre, String apellido, String dni, LocalDate fechaNacimiento, String email) {}
  private record DatosJuridica(String razonSocial, String cuit, String rubroNombre, String rubroDescripcion, String repNombre, String repApellido, String repEmail) {}
  private record DatosEntidad(String razonSocial, String descripcion, String telefono, String repNombre, String repApellido, String repEmail, String calle, Integer altura, Double latitud, Double longitud) {}

  private static final List<DatosHumano> HUMANOS = List.of(
    new DatosHumano("Juan", "Perez", "35123456", LocalDate.of(1990, 5, 20), "juan.perez@gmail.com"),
    new DatosHumano("Lucía", "Fernández", "36234567", LocalDate.of(1988, 3, 12), "lucia.fernandez@gmail.com"),
    new DatosHumano("Martín", "Gómez", "37345678", LocalDate.of(1995, 11, 2), "martin.gomez@gmail.com"),
    new DatosHumano("Sofía", "Díaz", "38456789", LocalDate.of(1992, 7, 30), "sofia.diaz@gmail.com"),
    new DatosHumano("Nicolás", "Romero", "39567890", LocalDate.of(1998, 1, 15), "nicolas.romero@gmail.com")
  );

  private static final List<DatosJuridica> JURIDICAS = List.of(
    new DatosJuridica("Distribuidora Solidaria S.A.", "30712345678", "Alimentos", "Distribución de productos alimenticios", "María", "Gómez", "contacto@distribuidorasolidaria.com"),
    new DatosJuridica("Textiles del Sur S.R.L.", "30723456789", "Textil", "Fabricación y donación de indumentaria", "Pedro", "Alvarez", "contacto@textilesdelsur.com"),
    new DatosJuridica("Supermercados Norte S.A.", "30734567890", "Comercio", "Cadena de supermercados", "Carla", "Suárez", "contacto@superconorte.com"),
    new DatosJuridica("Muebles La Económica S.R.L.", "30745678901", "Mobiliario", "Fabricación de muebles", "Jorge", "Medina", "contacto@lamueblera.com"),
    new DatosJuridica("Panificadora Central S.A.", "30756789012", "Alimentos", "Producción de panificados", "Valeria", "Rossi", "contacto@panificadoracentral.com")
  );

  private static final List<DatosEntidad> ENTIDADES = List.of(
    new DatosEntidad("Comedor Los Piletones", "Comedor comunitario en Villa Lugano", "1144556677", "Ivan", "Ales", "walterhugoelperro@gmail.com", "Plumerillo", 3995, -34.6650, -58.4485),
    new DatosEntidad("Comedor San Cayetano", "Comedor barrial en Liniers", "1133221144", "Rosa", "Benítez", "comedorsancayetano@gmail.com", "Cuzco", 150, -34.6379, -58.5281),
    new DatosEntidad("Hogar de Día Esperanza", "Hogar de día para adultos mayores", "1155667788", "Carlos", "Ibarra", "hogaresperanza@gmail.com", "Av. Cabildo", 2230, -34.5610, -58.4582),
    new DatosEntidad("Merendero El Progreso", "Merendero infantil en Flores", "1166778899", "Marcela", "Ruiz", "merenderoprogreso@gmail.com", "Av. Rivadavia", 6850, -34.6295, -58.4632),
    new DatosEntidad("Fundación Manos Solidarias", "Fundación de asistencia social", "1177889900", "Diego", "Paz", "manossolidarias@gmail.com", "Defensa", 1050, -34.6206, -58.3714)
  );

  @Override
  @Transactional
  public void run(@NonNull ApplicationArguments args) {
    if (entidadBeneficiariaRepository.count() > 0) return; // Evitar duplicados si ya hay datos

    Subcategoria subLeche = obtenerSubcategoriaPorNombre("Leche larga vida");
    Subcategoria subCamperas = obtenerSubcategoriaPorNombre("Camperas");
    Subcategoria subSilla = obtenerSubcategoriaPorNombre("Sillas");
    Subcategoria subArroz = obtenerSubcategoriaPorNombre("Arroz");
    Subcategoria subYogurt = obtenerSubcategoriaPorNombre("Yogurt");

    List<PersonaHumana> humanos = new ArrayList<>();
    List<PersonaJuridica> juridicos = new ArrayList<>();
    List<EntidadBeneficiaria> entidades = new ArrayList<>();

    for (int i = 0; i < 5; i++) {
      PersonaHumana humano = personaHumanaRepository.saveAndFlush(crearPersonaHumana(HUMANOS.get(i)));
      humano.vincularUsuario((long) (2 + i));
      personaHumanaRepository.save(humano);
      humanos.add(humano);

      PersonaJuridica juridico = crearPersonaJuridica(JURIDICAS.get(i));
      juridico.vincularUsuario((long) (7 + i));
      personaJuridicaRepository.save(juridico);
      juridicos.add(juridico);

      EntidadBeneficiaria entidad = crearEntidadBeneficiaria(ENTIDADES.get(i));
      entidad.vincularUsuario((long) (12 + i));
      entidadBeneficiariaRepository.save(entidad);
      entidades.add(entidad);
    }

    // Lotes en depósito y entregas históricas diferenciadas por entidad para reflejar niveles reales de atención:
    // eb1 (12 entregas), eb2 (9), eb3 (6), eb4 (1 entrega), eb5 (0 entregas - sub-atendida).
    for (int i = 0; i < 5; i++) {
      PersonaHumana humano = humanos.get(i);
      PersonaJuridica juridico = juridicos.get(i);
      EntidadBeneficiaria entidad = entidades.get(i);

      registrarLoteEnDeposito(new LoteDeDonacion(humano, "Donación de provisiones mensuales", nuevosItemsEnDeposito(subLeche, subSilla)));
      registrarLoteEnDeposito(new LoteDeDonacion(juridico, "Donación empresarial mensual", nuevosItemsEnDeposito(subLeche, subSilla)));

      if (i < 3) {
        registrarEntregasCompletasParaEntidad(
          new LoteDeDonacion(humano, "Refuerzo alimentario, equipamiento y campaña de invierno", nuevosItemsEntregados(subLeche, subCamperas, subSilla)),
          entidad, subLeche, subCamperas, subSilla
        );
        registrarEntregasCompletasParaEntidad(
          new LoteDeDonacion(juridico, "Campaña empresarial de donación", nuevosItemsEntregados(subLeche, subCamperas, subSilla)),
          entidad, subLeche, subCamperas, subSilla
        );
      } else if (i == 3) {
        // eb4 recibe una única entrega histórica (queda sub-atendida con 1 entrega trimestral)
        registrarEntregaSimpleParaEntidad(humano, entidad, subLeche);
        registrarEntregasCompletasParaEntidad(
          new LoteDeDonacion(juridico, "Campaña empresarial de donación", nuevosItemsEntregados(subLeche, subCamperas, subSilla)),
          entidades.getFirst(), subLeche, subCamperas, subSilla
        );
      } else {
        // eb5 permanece con 0 entregas trimestrales (máxima prioridad de atención)
        registrarEntregasCompletasParaEntidad(
          new LoteDeDonacion(humano, "Refuerzo alimentario, equipamiento y campaña de invierno", nuevosItemsEntregados(subLeche, subCamperas, subSilla)),
          entidades.getFirst(), subLeche, subCamperas, subSilla
        );
        registrarEntregasCompletasParaEntidad(
          new LoteDeDonacion(juridico, "Campaña empresarial de donación", nuevosItemsEntregados(subLeche, subCamperas, subSilla)),
          entidades.get(1), subLeche, subCamperas, subSilla
        );
      }

      registrarNecesidadesPendientes(entidad, subLeche, subCamperas, subSilla, i);
    }

    sembrarEscenarioSinCombinacion(subArroz, juridicos.getFirst(), entidades);
    sembrarDonacionSinNecesidadesActivas(subYogurt, humanos.getFirst());
  }

  private Subcategoria obtenerSubcategoriaPorNombre(String nombre) {
    return subcategoriaRepository.findByNombreIgnoreCase(nombre)
      .orElseThrow(() -> new IllegalStateException("No se encontró la subcategoría " + nombre));
  }

  private void registrarEntregasCompletasParaEntidad(
      LoteDeDonacion lote,
      EntidadBeneficiaria destino,
      Subcategoria subLeche,
      Subcategoria subCamperas,
      Subcategoria subSilla
  ) {
    Necesidad necLeche = necesidadRepository.save(new Necesidad(subLeche, "Necesitamos leche para el desayuno de 50 chicos", null, 100, destino));
    Necesidad necCamperas = necesidadRepository.save(new Necesidad(subCamperas, "Abrigo de invierno urgente para las familias", null, 60, destino));
    Necesidad necSilla = necesidadRepository.save(new Necesidad(subSilla, "Necesitamos sillas para el comedor comunitario", null, 10, destino));

    registrarLoteEntregado(lote, necLeche, necCamperas, necSilla, subLeche, subCamperas, subSilla);
  }

  private void registrarEntregaSimpleParaEntidad(
      PersonaHumana donante,
      EntidadBeneficiaria destino,
      Subcategoria subLeche
  ) {
    final int cantidad = 20;
    final String descripcionLote = "Refuerzo inicial de desayuno comunitario";
    Necesidad necLeche = necesidadRepository.save(new Necesidad(subLeche, "Desayuno comunitario semanal", null, cantidad, destino));
    Bien bien = new Bien(
      subLeche, "Packs de leche larga vida entera", LocalDate.now().plusMonths(5), null,
      new Foto("/images/cards/comedor.jpeg", "Entrega de leche larga vida"),
      new Medida(10.0, Unidad.CENTIMETROS), new Medida(10.0, Unidad.CENTIMETROS), new Medida(20.0, Unidad.CENTIMETROS),
      new Medida(1.0, Unidad.KILOGRAMOS)
    );
    LoteDeDonacion lote = new LoteDeDonacion(donante, descripcionLote, List.of(new ItemBien(bien, cantidad)));
    loteRepository.save(lote);
    List<DonacionSegmentada> segmentadas = segmentador.segmentarCarga(lote);
    for (DonacionSegmentada donacion : segmentadas) {
      donacion.asignarA(necLeche);
      necLeche.registrarProgreso(donacion.obtenerCantidadTotal());
      donacion.cambiarEstado(EstadoDonacion.LISTA_PARA_ENTREGAR, "Preparada para despacho");
      donacion.cambiarEstado(EstadoDonacion.EN_TRASLADO, "En viaje hacia la entidad beneficiaria");
      donacion.cambiarEstado(EstadoDonacion.ENTREGADA, "Recepción confirmada por la entidad beneficiaria");
    }
    donacionSegmentadaRepository.saveAll(segmentadas);
    necesidadRepository.save(necLeche);
  }

  /**
   * Genera 1 donación de Arroz en depósito y 20 necesidades activas con Top 10 disjuntos:
   * - 10 necesidades de alta afinidad semántica en entidades ya atendidas (eb1..eb3)
   * - 10 necesidades de baja afinidad semántica en entidades sub-atendidas (eb4..eb5)
   * Así la intersección entre Compatibilidad Semántica y Prioridad a SubAtendidos resulta vacía
   * y se devuelven ambas listas por separado.
   */
  private void sembrarEscenarioSinCombinacion(
      Subcategoria subArroz,
      PersonaJuridica donante,
      List<EntidadBeneficiaria> entidades
  ) {
    String[] descripcionesSemanticas = {
      "Arroz", "Arroz fino", "Arroz largo", "Arroz doble", "Arroz grano",
      "Arroz comun", "Arroz blanco", "Arroz seco", "Arroz kilo", "Arroz bolsa"
    };
    int[] objetivosSemanticos = { 10, 10, 11, 11, 12, 10, 11, 12, 10, 11 };

    List<Necesidad> necesidadesArroz = new ArrayList<>(20);
    for (int i = 0; i < 10; i++) {
      EntidadBeneficiaria entidadAtendida = entidades.get(i % 3); // eb1, eb2, eb3
      necesidadesArroz.add(new Necesidad(
        subArroz,
        descripcionesSemanticas[i],
        null,
        objetivosSemanticos[i],
        entidadAtendida
      ));
    }

    String[] descripcionesSubatendidas = {
      "Provisión mensual general de víveres secos para viandas escolares del comedor barrial",
      "Refuerzo alimentario comunitario periódico para familias asistidas en merendero",
      "Insumos básicos de despensa para preparación diaria de almuerzos solidarios",
      "Aprovisionamiento mensual de mercadería seca para bolsones familiares de emergencia",
      "Stock mensual de cocina comunitaria para asistencia nutricional de adultos mayores",
      "Mercadería variada de almacén para planificación mensual de comidas comunitarias",
      "Refuerzo periódico de alimentos no perecederos para jornadas solidarias barriales",
      "Suministro mensual de despensa comunitaria destinado a hogares en situación vulnerable",
      "Abastecimiento periódico de cocina para viandas nocturnas de asistencia social",
      "Provisión comunitaria mensual de insumos generales para desayunos y cenas solidarias"
    };
    int[] objetivosSubatendidos = { 250, 280, 300, 320, 350, 360, 380, 400, 420, 450 };

    for (int i = 0; i < 10; i++) {
      EntidadBeneficiaria entidadSubatendida = (i < 5) ? entidades.get(4) : entidades.get(3); // eb5 y eb4
      necesidadesArroz.add(new Necesidad(
        subArroz,
        descripcionesSubatendidas[i],
        Periodo.MENSUAL,
        objetivosSubatendidos[i],
        entidadSubatendida
      ));
    }

    necesidadRepository.saveAll(necesidadesArroz);

    Bien bienArroz = new Bien(
      subArroz, "Arroz largo fino paquete x 1kg", LocalDate.now().plusMonths(8), null, null,
      new Medida(20.0, Unidad.CENTIMETROS), new Medida(15.0, Unidad.CENTIMETROS), new Medida(10.0, Unidad.CENTIMETROS),
      new Medida(1.0, Unidad.KILOGRAMOS)
    );
    registrarLoteEnDeposito(new LoteDeDonacion(
      donante,
      "Donación especial de granos para comedores",
      List.of(new ItemBien(bienArroz, 10))
    ));
  }

  private void sembrarDonacionSinNecesidadesActivas(Subcategoria subYogurt, PersonaHumana donante) {
    Bien bienYogurt = new Bien(
      subYogurt, "Yogurt bebible entero pack", LocalDate.now().plusWeeks(3), null, null,
      new Medida(12.0, Unidad.CENTIMETROS), new Medida(12.0, Unidad.CENTIMETROS), new Medida(22.0, Unidad.CENTIMETROS),
      new Medida(1.0, Unidad.KILOGRAMOS)
    );
    registrarLoteEnDeposito(new LoteDeDonacion(
      donante,
      "Donación de yogures refrigerados sin solicitudes activas",
      List.of(new ItemBien(bienYogurt, 6))
    ));
  }

  private void registrarNecesidadesPendientes(
      EntidadBeneficiaria entidad,
      Subcategoria subLeche,
      Subcategoria subCamperas,
      Subcategoria subSilla,
      int indiceEntidad
  ) {
    // Objetivos para testing: algunos bajos (1 o 2) para completar la necesidad con una sola donación en depósito,
    // y otros moderados para probar asignaciones parciales y progreso incremental.
    int[] objetivosLeche = { 1, 1, 5, 1, 10 };
    int[] objetivosCamperas = { 1, 5, 10, 1, 15 };
    int[] objetivosSilla = { 2, 2, 6, 2, 8 };

    Necesidad nuevaLeche = new Necesidad(
      subLeche,
      "Refuerzo de leche larga vida para meriendas comunitarias",
      null,
      objetivosLeche[indiceEntidad],
      entidad
    );

    Necesidad nuevaCamperas = new Necesidad(
      subCamperas,
      "Camperas y ropa de abrigo para campaña de invierno",
      null,
      objetivosCamperas[indiceEntidad],
      entidad
    );

    Necesidad nuevaSilla = new Necesidad(
      subSilla,
      "Sillas de comedor para equipamiento de mesas comunitarias",
      null,
      objetivosSilla[indiceEntidad],
      entidad
    );

    necesidadRepository.saveAll(List.of(nuevaLeche, nuevaCamperas, nuevaSilla));
  }

  private List<ItemBien> nuevosItemsEnDeposito(Subcategoria subLeche, Subcategoria subSilla) {
    Bien bienLeche = new Bien(
      subLeche, "Leche entera La Serenisima", LocalDate.now().plusMonths(3), null, null,
      new Medida(10.0, Unidad.CENTIMETROS), new Medida(10.0, Unidad.CENTIMETROS), new Medida(20.0, Unidad.CENTIMETROS),
      new Medida(1.0, Unidad.KILOGRAMOS)
    );
    ItemBien itemLeche = new ItemBien(bienLeche, 1);

    Bien bienSilla = new Bien(
      subSilla, "Sillas de Madera", null, EstadoDeUso.USADO, null,
      new Medida(5.0, Unidad.CENTIMETROS), new Medida(15.0, Unidad.CENTIMETROS), new Medida(5.0, Unidad.CENTIMETROS),
      new Medida(0.5, Unidad.KILOGRAMOS)
    );
    ItemBien itemSilla = new ItemBien(bienSilla, 2);

    return List.of(itemLeche, itemSilla);
  }

  private List<ItemBien> nuevosItemsEntregados(Subcategoria subLeche, Subcategoria subCamperas, Subcategoria subSilla) {
    Bien bienLecheEntregada = new Bien(
      subLeche, "Packs de leche larga vida entera", LocalDate.now().plusMonths(5), null,
      new Foto("/images/cards/comedor.jpeg", "Pallets de leche larga vida en depósito"),
      new Medida(10.0, Unidad.CENTIMETROS), new Medida(10.0, Unidad.CENTIMETROS), new Medida(20.0, Unidad.CENTIMETROS),
      new Medida(1.0, Unidad.KILOGRAMOS)
    );
    ItemBien itemLecheEntregada = new ItemBien(bienLecheEntregada, 100);

    Bien bienCamperasEntregadas = new Bien(
      subCamperas, "Camperas térmicas de abrigo", null, EstadoDeUso.NUEVO, null,
      new Medida(40.0, Unidad.CENTIMETROS), new Medida(30.0, Unidad.CENTIMETROS), new Medida(15.0, Unidad.CENTIMETROS),
      new Medida(1.0, Unidad.KILOGRAMOS)
    );
    ItemBien itemCamperasEntregadas = new ItemBien(bienCamperasEntregadas, 60);

    Bien bienSillasEntregadas = new Bien(
      subSilla, "Sillas reforzadas para comedor", null, EstadoDeUso.NUEVO, null,
      new Medida(45.0, Unidad.CENTIMETROS), new Medida(45.0, Unidad.CENTIMETROS), new Medida(80.0, Unidad.CENTIMETROS),
      new Medida(3.0, Unidad.KILOGRAMOS)
    );
    ItemBien itemSillasEntregadas = new ItemBien(bienSillasEntregadas, 10);

    return List.of(itemLecheEntregada, itemCamperasEntregadas, itemSillasEntregadas);
  }

  private void registrarLoteEnDeposito(LoteDeDonacion lote) {
    loteRepository.save(lote);
    List<DonacionSegmentada> segmentadas = segmentador.segmentarCarga(lote);
    donacionSegmentadaRepository.saveAll(segmentadas);
  }

  private void registrarLoteEntregado(LoteDeDonacion lote, Necesidad necesidadLeche, Necesidad necesidadCamperas, Necesidad necesidadSilla, Subcategoria subLeche, Subcategoria subCamperas, Subcategoria subSilla) {
    loteRepository.save(lote);
    List<DonacionSegmentada> segmentadas = segmentador.segmentarCarga(lote);

    for (DonacionSegmentada donacion : segmentadas) {
      Long subId = donacion.getSubCategoria().getId();
      if (subId.equals(subLeche.getId())) {
        donacion.asignarA(necesidadLeche);
        necesidadLeche.registrarProgreso(donacion.obtenerCantidadTotal());
      } else if (subId.equals(subCamperas.getId())) {
        donacion.asignarA(necesidadCamperas);
        necesidadCamperas.registrarProgreso(donacion.obtenerCantidadTotal());
        donacion.setFoto(new Foto("/images/cards/abrigos.jpeg", "Entrega de camperas confirmada en el comedor"));
      } else if (subId.equals(subSilla.getId())) {
        donacion.asignarA(necesidadSilla);
        necesidadSilla.registrarProgreso(donacion.obtenerCantidadTotal());
      }

      donacion.cambiarEstado(EstadoDonacion.LISTA_PARA_ENTREGAR, "Preparada para despacho");
      donacion.cambiarEstado(EstadoDonacion.EN_TRASLADO, "En viaje hacia la entidad beneficiaria");
      donacion.cambiarEstado(EstadoDonacion.ENTREGADA, "Recepción confirmada por la entidad beneficiaria");
    }

    donacionSegmentadaRepository.saveAll(segmentadas);
    necesidadRepository.saveAll(List.of(necesidadLeche, necesidadCamperas, necesidadSilla));
  }

  private PersonaHumana crearPersonaHumana(DatosHumano datos) {
    Documento dni = new Documento(TipoDocumento.DNI, datos.dni());
    Ubicacion ubicacion = new Ubicacion(-34.5986, -58.4201);
    Direccion direccionDonante = new Direccion(ubicacion, "Av. Corrientes", 1234, "CABA", "Buenos Aires", "Argentina");
    MedioContacto emailContacto = new MedioContacto(datos.email(), TipoMedioContacto.CORREO, true);

    return new PersonaHumana(
      datos.nombre(),
      datos.apellido(),
      datos.fechaNacimiento(),
      dni,
      Genero.MASCULINO,
      direccionDonante,
      List.of(emailContacto)
    );
  }

  private PersonaJuridica crearPersonaJuridica(DatosJuridica datos) {
    Documento cuit = new Documento(TipoDocumento.CUIT, datos.cuit());
    Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);
    Direccion direccionJuridica = new Direccion(ubicacion, "Av. Rivadavia", 5000, "CABA", "Buenos Aires", "Argentina");
    MedioContacto emailContacto = new MedioContacto(datos.repEmail(), TipoMedioContacto.CORREO, true);
    MedioContacto emailRepresentante = new MedioContacto(datos.repEmail(), TipoMedioContacto.CORREO, true);
    Rubro rubro = new Rubro(datos.rubroNombre(), datos.rubroDescripcion());
    Representante representante = new Representante(datos.repNombre(), datos.repApellido(), emailRepresentante);

    return new PersonaJuridica(
      datos.razonSocial(),
      cuit,
      TipoPersonaJuridica.EMPRESA,
      rubro,
      List.of(emailContacto),
      List.of(representante),
      direccionJuridica
    );
  }

  private EntidadBeneficiaria crearEntidadBeneficiaria(DatosEntidad datos) {
    Ubicacion ubicacion = new Ubicacion(datos.latitud(), datos.longitud());
    Direccion direccion = new Direccion(ubicacion, datos.calle(), datos.altura(), "CABA", "Buenos Aires", "Argentina");
    MedioContacto medioRep = new MedioContacto(datos.repEmail(), TipoMedioContacto.CORREO, true);
    Representante representante = new Representante(datos.repNombre(), datos.repApellido(), medioRep);
    Foto foto = new Foto("/images/cards/hogar.jpeg", "Imagen ilustrativa de la entidad beneficiaria");

    return new EntidadBeneficiaria(
      datos.razonSocial(),
      datos.descripcion(),
      direccion,
      datos.telefono(),
      foto,
      List.of(representante)
    );
  }
}
