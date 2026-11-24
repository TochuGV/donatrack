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
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.RegistroEstadoDonacion;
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
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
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

  private record DatosHumano(
      String nombre, String apellido, String dni, LocalDate fechaNacimiento,
      Genero genero, String email, String calle, Integer altura, Double latitud, Double longitud
  ) {}

  private record DatosJuridica(
      String razonSocial, String cuit, String rubroNombre, String rubroDescripcion,
      String repNombre, String repApellido, String repEmail,
      String calle, Integer altura, Double latitud, Double longitud
  ) {}

  private record DatosEntidad(
      String razonSocial, String descripcion, String telefono,
      String repNombre, String repApellido, String repEmail,
      String calle, Integer altura, Double latitud, Double longitud,
      String fotoUrl, String fotoDescripcion
  ) {}

  private static final String IMG_LECHE = "/images/bienes/leche-larga-vida.webp";
  private static final String IMG_YOGURT = "/images/bienes/yogurt-bebible.webp";
  private static final String IMG_FIDEOS = "/images/bienes/fideos-secos.webp";
  private static final String IMG_HARINA = "/images/bienes/harina-trigo.webp";
  private static final String IMG_PANIFICADOS = "/images/bienes/panificados.webp";
  private static final String IMG_ENLATADOS = "/images/bienes/enlatados-conservas.webp";
  private static final String IMG_ARROZ = "/images/bienes/arroz-granos.webp";
  private static final String IMG_YERBA = "/images/bienes/yerba-mate-infusiones.webp";
  private static final String IMG_CAMPERAS = "/images/bienes/camperas-abrigo.webp";
  private static final String IMG_ROPA_INFANTIL = "/images/bienes/ropa-infantil.webp";
  private static final String IMG_ZAPATILLAS = "/images/bienes/zapatillas-calzado.webp";
  private static final String IMG_SILLAS = "/images/bienes/sillas-comedor.webp";
  private static final String IMG_FRAZADAS = "/images/bienes/frazadas-colchones.webp";
  private static final String IMG_HIGIENE = "/images/bienes/higiene-panales.webp";
  private static final String IMG_LIMPIEZA = "/images/bienes/limpieza-hogar.webp";
  private static final String IMG_UTILES = "/images/bienes/utiles-escolares.webp";

  private static final List<DatosHumano> HUMANOS = List.of(
      new DatosHumano("Juan", "Pérez", "35123456", LocalDate.of(1990, 5, 20), Genero.MASCULINO,
          "juan.perez@gmail.com", "Av. Santa Fe", 3420, -34.5889, -58.4135),
      new DatosHumano("Lucía", "Fernández", "36234567", LocalDate.of(1988, 3, 12), Genero.FEMENINO,
          "lucia.fernandez@gmail.com", "Av. Rivadavia", 4980, -34.6186, -58.4368),
      new DatosHumano("Martín", "Gómez", "37345678", LocalDate.of(1995, 11, 2), Genero.MASCULINO,
          "martin.gomez@gmail.com", "Av. Medrano", 780, -34.6012, -58.4203),
      new DatosHumano("Sofía", "Díaz", "38456789", LocalDate.of(1992, 7, 30), Genero.FEMENINO,
          "sofia.diaz@gmail.com", "Av. Boedo", 910, -34.6249, -58.4164),
      new DatosHumano("Nicolás", "Romero", "39567890", LocalDate.of(1998, 1, 15), Genero.MASCULINO,
          "nicolas.romero@gmail.com", "Av. Elcano", 3150, -34.5762, -58.4551)
  );

  private static final List<DatosJuridica> JURIDICAS = List.of(
      new DatosJuridica("Distribuidora Solidaria S.A.", "30712345678", "Alimentos",
          "Distribución mayorista de alimentos secos y lácteos", "María", "Gómez",
          "contacto@distribuidorasolidaria.com", "Av. Montes de Oca", 1420, -34.6451, -58.3742),
      new DatosJuridica("Textiles del Sur S.R.L.", "30723456789", "Textil",
          "Fabricación y donación de indumentaria de abrigo e infantil", "Pedro", "Álvarez",
          "contacto@textilesdelsur.com", "Av. Avellaneda", 2840, -34.6277, -58.4691),
      new DatosJuridica("Supermercados Norte S.A.", "30734567890", "Comercio",
          "Cadena de supermercados con programa de recupero alimentario y limpieza", "Carla", "Suárez",
          "contacto@superconorte.com", "Av. Cabildo", 3680, -34.5495, -58.4682),
      new DatosJuridica("Muebles La Económica S.R.L.", "30745678901", "Mobiliario",
          "Fabricación de equipamiento y mobiliario para comedores y escuelas", "Jorge", "Medina",
          "contacto@lamueblera.com", "Av. Juan B. Alberdi", 6210, -34.6557, -58.5038),
      new DatosJuridica("Panificadora Central S.A.", "30756789012", "Panificados",
          "Producción diaria de panificados y galletitas", "Valeria", "Rossi",
          "contacto@panificadoracentral.com", "Av. Caseros", 2950, -34.6366, -58.4041)
  );

  private static final List<DatosEntidad> ENTIDADES = List.of(
      new DatosEntidad("Comedor Los Piletones",
          "Comedor comunitario en Villa Lugano que brinda almuerzos y meriendas a más de 300 familias.",
          "1144556677", "Iván", "Ales", "walterhugoelperro@gmail.com",
          "Plumerillo", 3995, -34.6650, -58.4485,
          "/images/entidades/comedor-piletones.webp", "Salón principal del Comedor Los Piletones"),
      new DatosEntidad("Comedor San Cayetano",
          "Comedor barrial en Liniers con asistencia diaria a vecinos y familias del barrio.",
          "1133221144", "Rosa", "Benítez", "comedorsancayetano@gmail.com",
          "Cuzco", 150, -34.6379, -58.5281,
          "/images/entidades/comedor-san-cayetano.webp", "Comedor comunitario San Cayetano en Liniers"),
      new DatosEntidad("Hogar de Día Esperanza",
          "Hogar de día en Belgrano dedicado al cuidado y acompañamiento de adultos mayores.",
          "1155667788", "Carlos", "Ibarra", "hogaresperanza@gmail.com",
          "Av. Cabildo", 2230, -34.5610, -58.4582,
          "/images/entidades/hogar-esperanza.webp", "Espacio de encuentro del Hogar de Día Esperanza"),
      new DatosEntidad("Merendero El Progreso",
          "Merendero infantil y apoyo escolar en Flores para niños y niñas de nivel primario.",
          "1166778899", "Marcela", "Ruiz", "merenderoprogreso@gmail.com",
          "Av. Rivadavia", 6850, -34.6295, -58.4632,
          "/images/entidades/merendero-progreso.webp", "Aula y merendero infantil El Progreso en Flores"),
      new DatosEntidad("Fundación Manos Solidarias",
          "Fundación de asistencia social y banco barrial de ropa y alimentos en San Telmo.",
          "1177889900", "Diego", "Paz", "manossolidarias@gmail.com",
          "Defensa", 1050, -34.6206, -58.3714,
          "/images/entidades/fundacion-manos.webp", "Depósito solidario de la Fundación Manos Solidarias")
  );

  @Override
  @Transactional
  public void run(@NonNull ApplicationArguments args) {
    if (entidadBeneficiariaRepository.count() > 0) return;

    // Subcategorías utilizadas en todos los flujos y rubros
    Subcategoria subLeche = obtenerSubcategoria("Leche larga vida");
    Subcategoria subYogurt = obtenerSubcategoria("Yogurt");
    Subcategoria subFideos = obtenerSubcategoria("Fideos secos");
    Subcategoria subHarina = obtenerSubcategoria("Harina de trigo");
    Subcategoria subPanLactal = obtenerSubcategoria("Pan Lactal");
    Subcategoria subPanIntegral = obtenerSubcategoria("Pan Integral");
    Subcategoria subGalletitas = obtenerSubcategoria("Galletitas de Agua");
    Subcategoria subTomateLata = obtenerSubcategoria("Tomate en lata");
    Subcategoria subAtunLata = obtenerSubcategoria("Atun en Lata");
    Subcategoria subArroz = obtenerSubcategoria("Arroz");
    Subcategoria subYerba = obtenerSubcategoria("Yerba mate");
    Subcategoria subTeNegro = obtenerSubcategoria("Te Negro");
    Subcategoria subRopaInfantil = obtenerSubcategoria("Ropa infantil");
    Subcategoria subZapatillasInf = obtenerSubcategoria("Zapatillas Infantiles");
    Subcategoria subCamperas = obtenerSubcategoria("Camperas");
    Subcategoria subSillas = obtenerSubcategoria("Sillas");
    Subcategoria subColchones = obtenerSubcategoria("Colchones");
    Subcategoria subFrazadas = obtenerSubcategoria("Frazadas");
    Subcategoria subPanales = obtenerSubcategoria("Pañales");
    Subcategoria subDetergente = obtenerSubcategoria("Detergente");
    Subcategoria subLavandina = obtenerSubcategoria("Lavandina");
    Subcategoria subCuadernos = obtenerSubcategoria("Cuadernos");
    Subcategoria subMochilas = obtenerSubcategoria("Mochilas");

    // 1. Actores (IDs alineados con UsuarioSeeder: ph1..5 -> 2..6, pj1..5 -> 7..11, eb1..5 -> 12..16)
    List<PersonaHumana> humanos = new ArrayList<>();
    List<PersonaJuridica> juridicos = new ArrayList<>();
    List<EntidadBeneficiaria> entidades = new ArrayList<>();

    for (int i = 0; i < 5; i++) {
      PersonaHumana humano = personaHumanaRepository.saveAndFlush(crearPersonaHumana(HUMANOS.get(i)));
      humano.vincularUsuario((long) (2 + i));
      personaHumanaRepository.saveAndFlush(humano);
      humanos.add(humano);

      PersonaJuridica juridico = personaJuridicaRepository.saveAndFlush(crearPersonaJuridica(JURIDICAS.get(i)));
      juridico.vincularUsuario((long) (7 + i));
      personaJuridicaRepository.saveAndFlush(juridico);
      juridicos.add(juridico);

      EntidadBeneficiaria entidad = entidadBeneficiariaRepository.saveAndFlush(crearEntidadBeneficiaria(ENTIDADES.get(i)));
      entidad.vincularUsuario((long) (12 + i));
      entidadBeneficiariaRepository.saveAndFlush(entidad);
      entidades.add(entidad);
    }

    PersonaHumana ph1 = humanos.get(0); // Juan Pérez
    PersonaHumana ph2 = humanos.get(1); // Lucía Fernández (protagonista Flujo 6 + Flujo 8)
    PersonaHumana ph3 = humanos.get(2); // Martín Gómez (protagonista Flujo 3 + Error 1)
    PersonaHumana ph4 = humanos.get(3); // Sofía Díaz
    PersonaHumana ph5 = humanos.get(4); // Nicolás Romero (protagonista Error 3)

    PersonaJuridica pj1 = juridicos.get(0); // Distribuidora Solidaria S.A.
    PersonaJuridica pj2 = juridicos.get(1); // Textiles del Sur S.R.L.
    PersonaJuridica pj3 = juridicos.get(2); // Supermercados Norte S.A.
    PersonaJuridica pj4 = juridicos.get(3); // Muebles La Económica S.R.L.
    PersonaJuridica pj5 = juridicos.get(4); // Panificadora Central S.A.

    EntidadBeneficiaria eb1 = entidades.get(0); // Comedor Los Piletones (12 entregas)
    EntidadBeneficiaria eb2 = entidades.get(1); // Comedor San Cayetano (9 entregas)
    EntidadBeneficiaria eb3 = entidades.get(2); // Hogar de Día Esperanza (6 entregas)
    EntidadBeneficiaria eb4 = entidades.get(3); // Merendero El Progreso (1 entrega - sub-atendida)
    EntidadBeneficiaria eb5 = entidades.get(4); // Fundación Manos Solidarias (0 entregas - máxima prioridad)

    // =========================================================================
    // 2. DONACIONES EN_TRASLADO CON IDs DETERMINÍSTICOS #1 Y #2 (Flujo 6 y Error 3)
    //    Coinciden exactamente con LogisticaSeeder (Ruta EN_PROCESO / Viaje activo).
    // =========================================================================
    Necesidad necFlujo6 = necesidadRepository.saveAndFlush(new Necesidad(
        subLeche,
        "Leche larga vida para desayunos comunitarios del barrio",
        null,
        60,
        eb2
    ));
    DonacionSegmentada donFlujo6 = sembrarDonacionEnTraslado(
        ph2,
        "Aporte solidario de lácteos para desayunos en Liniers",
        bienPerecedero(subLeche, "Packs de leche larga vida entera x 1L", 5, IMG_LECHE,
            "Packs de leche larga vida listos para despacho", 10, 10, 20, 1.0),
        40,
        necFlujo6,
        1
    );

    Necesidad necError3 = necesidadRepository.saveAndFlush(new Necesidad(
        subZapatillasInf,
        "Zapatillas infantiles nuevas para actividades escolares y deportivas",
        null,
        30,
        eb4
    ));
    DonacionSegmentada donError3 = sembrarDonacionEnTraslado(
        ph5,
        "Donación de calzado infantil para el merendero",
        bienUtilizable(subZapatillasInf, "Zapatillas deportivas infantiles talles 28 al 35", EstadoDeUso.NUEVO,
            IMG_ZAPATILLAS, "Pares de zapatillas infantiles nuevas para entrega", 26, 18, 11, 0.6),
        20,
        necError3,
        1
    );
    log.info("Donaciones EN_TRASLADO sincronizadas con logística | flujo6Id={} error3Id={}",
        donFlujo6.getId(), donError3.getId());

    // =========================================================================
    // 3. ENTREGAS HISTÓRICAS COMPLETAS (ENTREGADA)
    //    - Distribución trimestral exacta: eb1=12, eb2=9, eb3=6, eb4=1, eb5=0
    //    - Top 3 Landing Page (extraordinaria + foto entrega + mayor cantidad en 30d):
    //        #1: 180 Leche larga vida -> Comedor Los Piletones (leche-larga-vida.webp)
    //        #2: 140 Camperas         -> Comedor San Cayetano  (camperas-abrigo.webp)
    //        #3: 110 Mochilas         -> Merendero El Progreso (utiles-escolares.webp)
    // =========================================================================

    // --- eb1: Comedor Los Piletones (12 entregas) + escenarios completos de Flujo 7 ---
    // 1/12 (Landing Top 1 + Flujo 7 Extraordinaria Satisfecha 100%)
    sembrarEntregaCompleta(
        pj1, eb1,
        "Provisión extraordinaria de leche larga vida para desayunos y meriendas",
        "Necesitamos leche larga vida para reforzar desayunos de 180 chicos",
        null, 180, 180,
        bienPerecedero(subLeche, "Packs de leche larga vida entera x 1L", 6, IMG_LECHE,
            "Pallets de leche larga vida entregados en depósito", 10, 10, 20, 1.0),
        new Foto(IMG_LECHE, "Recepción confirmada de leche larga vida en Comedor Los Piletones"),
        3
    );

    // 2/12 (Flujo 7 Extraordinaria PARCIAL: 6 recibidas de 30 solicitadas -> 20%)
    Necesidad necSillasParcialEb1 = necesidadRepository.save(new Necesidad(
        subSillas,
        "Reposición de sillas de madera tras la inundación del salón comedor",
        null,
        30,
        eb1
    ));
    sembrarEntregaSobreNecesidadExistente(
        pj4, necSillasParcialEb1,
        "Primera tanda de sillas reforzadas de madera para el comedor",
        bienUtilizable(subSillas, "Sillas de madera reforzada para comedor comunitario", EstadoDeUso.USADO,
            IMG_SILLAS, "Sillas de madera entregadas en Comedor Los Piletones", 45, 45, 85, 4.2),
        6,
        new Foto(IMG_SILLAS, "Seis sillas de madera ya ubicadas en el salón comedor"),
        6
    );

    // 3/12 (Flujo 7 Recurrente SEMANAL ACTIVA en curso: 40 de 100 paquetes de fideos secos -> 40%)
    Necesidad necFideosRecurrenteEb1 = necesidadRepository.save(new Necesidad(
        subFideos,
        "Provisión semanal de fideos secos para almuerzos comunitarios",
        Periodo.SEMANAL,
        100,
        eb1
    ));
    sembrarEntregaSobreNecesidadExistente(
        ph1, necFideosRecurrenteEb1,
        "Entrega parcial de fideos secos para la semana en curso",
        bienPerecedero(subFideos, "Paquetes de fideos secos guiseros x 500g", 10, IMG_FIDEOS,
            "Paquetes de fideos secos recibidos en el comedor", 22, 12, 8, 0.5),
        40,
        new Foto(IMG_FIDEOS, "Paquetes de fideos secos entregados para viandas semanales"),
        4
    );

    // 4/12 (Flujo 7 Recurrente SEMANAL VENCIDA AYER para probar renovación automática)
    Necesidad necHarinaVencidaEb1 = new Necesidad(
        subHarina,
        "Harina de trigo semanal para elaboración de pan casero y pastas",
        Periodo.SEMANAL,
        60,
        eb1
    );
    necHarinaVencidaEb1.setFechaInicio(LocalDate.now().minusDays(8));
    necHarinaVencidaEb1.setFechaVencimiento(LocalDate.now().minusDays(1));
    necesidadRepository.save(necHarinaVencidaEb1);
    sembrarEntregaSobreNecesidadExistente(
        pj5, necHarinaVencidaEb1,
        "Entrega de bolsas de harina 000 para panificación del comedor",
        bienPerecedero(subHarina, "Bolsas de harina de trigo 000 x 1kg", 8, IMG_HARINA,
            "Bolsas de harina de trigo recibidas", 20, 12, 9, 1.0),
        60,
        new Foto(IMG_HARINA, "Harina de trigo entregada para panificación comunitaria"),
        8
    );
    // Dejamos fechaFinal en null solo si la evaluación diaria renueva por fechaVencimiento = hoy - 1
    necHarinaVencidaEb1.setFechaFinal(null);
    necesidadRepository.save(necHarinaVencidaEb1);

    // 5/12 a 12/12 en eb1 (variedad de categorías con fechas escalonadas en el trimestre)
    sembrarEntregaCompleta(pj5, eb1, "Envío de pan lactal fresco para meriendas",
        "Pan lactal para meriendas de los chicos del barrio", null, 50, 50,
        bienPerecedero(subPanLactal, "Pan lactal blanco rebanado x 500g", 2, IMG_PANIFICADOS,
            "Pan lactal entregado en el comedor", 28, 12, 12, 0.5),
        new Foto(IMG_PANIFICADOS, "Entrega de panificados frescos en Comedor Los Piletones"), 11);

    sembrarEntregaCompleta(pj1, eb1, "Conservas de tomate para salsas y guisos",
        "Tomate perita en lata para cocción diaria del comedor", null, 70, 70,
        bienPerecedero(subTomateLata, "Latas de tomate perita pelado x 400g", 14, IMG_ENLATADOS,
            "Conservas de tomate para cocina comunitaria", 8, 8, 11, 0.45),
        new Foto(IMG_ENLATADOS, "Conservas de tomate recibidas en cocina"), 15);

    sembrarEntregaCompleta(pj1, eb1, "Refuerzo de arroz largo fino para viandas",
        "Bolsas de arroz para menú semanal de familias", null, 65, 65,
        bienPerecedero(subArroz, "Arroz largo fino calidad 00000 x 1kg", 12, IMG_ARROZ,
            "Paquetes de arroz largo fino en cajas", 20, 14, 7, 1.0),
        new Foto(IMG_ARROZ, "Entrega de arroz largo fino confirmada"), 20);

    sembrarEntregaCompleta(ph1, eb1, "Yerba mate para desayunos y meriendas de padres",
        "Yerba mate elaborada con palo para desayunos comunitarios", null, 45, 45,
        bienPerecedero(subYerba, "Paquetes de yerba mate suave x 500g", 9, IMG_YERBA,
            "Paquetes de yerba mate en cajón solidario", 18, 10, 8, 0.5),
        new Foto(IMG_YERBA, "Yerba mate recibida para el desayuno comunitario"), 25);

    sembrarEntregaCompleta(pj2, eb1, "Campaña de abrigo barrial para familias",
        "Camperas impermeables de invierno para vecinos", null, 35, 35,
        bienUtilizable(subCamperas, "Camperas impermeables con polar interno", EstadoDeUso.NUEVO,
            IMG_CAMPERAS, "Camperas de abrigo dobladas para entrega", 42, 32, 12, 0.9),
        new Foto(IMG_CAMPERAS, "Camperas de abrigo entregadas en Villa Lugano"), 32);

    sembrarEntregaCompleta(pj3, eb1, "Insumos de limpieza para higiene de cocina",
        "Detergente concentrado para lavado de vajilla del comedor", null, 40, 40,
        bienGenerico(subDetergente, "Botellas de detergente biodegradable x 750ml",
            IMG_LIMPIEZA, "Artículos de limpieza para cocina comunitaria", 9, 9, 25, 0.8),
        new Foto(IMG_LIMPIEZA, "Insumos de limpieza recibidos en el comedor"), 38);

    sembrarEntregaCompleta(pj2, eb1, "Indumentaria infantil de media estación",
        "Ropa infantil para niños de 4 a 10 años", null, 55, 55,
        bienUtilizable(subRopaInfantil, "Conjuntos de remeras y pantalones infantiles", EstadoDeUso.NUEVO,
            IMG_ROPA_INFANTIL, "Ropa infantil clasificada por talle", 32, 24, 6, 0.35),
        new Foto(IMG_ROPA_INFANTIL, "Prendas infantiles entregadas a las familias"), 45);

    sembrarEntregaCompleta(ph4, eb1, "Galletitas de agua para copas de leche",
        "Galletitas de agua para acompañar meriendas escolares", null, 48, 48,
        bienPerecedero(subGalletitas, "Paquetes tripack de galletitas de agua", 7, IMG_PANIFICADOS,
            "Paquetes de galletitas para meriendas", 24, 12, 9, 0.35),
        new Foto(IMG_PANIFICADOS, "Galletitas recibidas para las meriendas"), 52);

    // --- eb2: Comedor San Cayetano (9 entregas) ---
    // 1/9 (Landing Top 2)
    sembrarEntregaCompleta(
        pj2, eb2,
        "Campaña solidaria de abrigo de invierno para familias de Liniers",
        "Camperas térmicas urgentes para campaña de invierno barrial",
        null, 140, 140,
        bienUtilizable(subCamperas, "Camperas térmicas acolchadas talles S a XL", EstadoDeUso.NUEVO,
            IMG_CAMPERAS, "Camperas térmicas clasificadas en contenedores", 42, 32, 12, 0.95),
        new Foto(IMG_CAMPERAS, "Entrega de camperas de abrigo confirmada en Comedor San Cayetano"),
        5
    );

    sembrarEntregaCompleta(pj1, eb2, "Fideos secos para olla comunitaria de Liniers",
        "Fideos secos tirabuzón para almuerzos de los sábados", null, 85, 85,
        bienPerecedero(subFideos, "Paquetes de fideos tirabuzón x 500g", 11, IMG_FIDEOS,
            "Fideos secos apilados para cocina", 22, 12, 8, 0.5),
        new Foto(IMG_FIDEOS, "Fideos secos recibidos en Comedor San Cayetano"), 10);

    sembrarEntregaCompleta(ph2, eb2, "Leche larga vida para copas de leche",
        "Leche entera larga vida para merienda infantil", null, 75, 75,
        bienPerecedero(subLeche, "Cajas de leche larga vida x 1L", 5, IMG_LECHE,
            "Packs de leche larga vida", 10, 10, 20, 1.0),
        new Foto(IMG_LECHE, "Entrega de leche larga vida en Liniers"), 14);

    sembrarEntregaCompleta(pj3, eb2, "Conservas de atún para refuerzo proteico",
        "Latas de atún al natural para menú infantil", null, 50, 50,
        bienPerecedero(subAtunLata, "Latas de atún desmenuzado al natural x 170g", 18, IMG_ENLATADOS,
            "Conservas enlatadas para despensa", 9, 9, 5, 0.2),
        new Foto(IMG_ENLATADOS, "Conservas recibidas en despensa del comedor"), 22);

    sembrarEntregaCompleta(pj5, eb2, "Pan integral rebanado para desayunos",
        "Pan integral fresco para desayunos saludables", null, 40, 40,
        bienPerecedero(subPanIntegral, "Pan integral con semillas x 500g", 2, IMG_PANIFICADOS,
            "Pan integral en cajones de panadería", 28, 12, 12, 0.5),
        new Foto(IMG_PANIFICADOS, "Pan integral entregado en Comedor San Cayetano"), 28);

    sembrarEntregaCompleta(ph3, eb2, "Yerba mate para jornadas solidarias",
        "Yerba mate para voluntariado y familias del comedor", null, 35, 35,
        bienPerecedero(subYerba, "Paquetes de yerba mate tradicional x 500g", 10, IMG_YERBA,
            "Yerba mate lista para entrega", 18, 10, 8, 0.5),
        new Foto(IMG_YERBA, "Yerba mate entregada en Liniers"), 36);

    sembrarEntregaCompleta(pj4, eb2, "Renovación de sillas del salón comedor",
        "Sillas de madera para mesas largas del comedor", null, 12, 12,
        bienUtilizable(subSillas, "Sillas de comedor en madera maciza", EstadoDeUso.NUEVO,
            IMG_SILLAS, "Sillas de madera listas para comedor", 45, 45, 85, 4.5),
        new Foto(IMG_SILLAS, "Doce sillas nuevas instaladas en el salón"), 44);

    sembrarEntregaCompleta(ph2, eb2, "Ropa infantil de abrigo liviano",
        "Prendas infantiles limpias para familias del barrio", null, 45, 45,
        bienUtilizable(subRopaInfantil, "Buzos y remeras de algodón infantil", EstadoDeUso.USADO,
            IMG_ROPA_INFANTIL, "Ropa infantil clasificada", 30, 22, 6, 0.35),
        new Foto(IMG_ROPA_INFANTIL, "Entrega de indumentaria infantil confirmada"), 51);

    sembrarEntregaCompleta(pj3, eb2, "Lavandina para desinfección del comedor",
        "Lavandina concentrada para limpieza de instalaciones", null, 30, 30,
        bienGenerico(subLavandina, "Botellas de lavandina concentrada x 1L",
            IMG_LIMPIEZA, "Productos de limpieza para desinfección", 9, 9, 28, 1.05),
        new Foto(IMG_LIMPIEZA, "Productos de desinfección recibidos"), 60);

    // --- eb3: Hogar de Día Esperanza (6 entregas) ---
    sembrarEntregaCompleta(pj2, eb3, "Frazadas de lana para temporada invernal",
        "Frazadas abrigadas para adultos mayores del hogar", null, 40, 40,
        bienUtilizable(subFrazadas, "Frazadas térmicas de lana polar 1 plaza", EstadoDeUso.NUEVO,
            IMG_FRAZADAS, "Frazadas dobladas en depósito", 40, 30, 14, 1.4),
        new Foto(IMG_FRAZADAS, "Frazadas entregadas en Hogar de Día Esperanza"), 9);

    sembrarEntregaCompleta(pj4, eb3, "Colchones individuales para sala de descanso",
        "Colchones de alta densidad para reposo de residentes", null, 10, 10,
        bienUtilizable(subColchones, "Colchones individuales de espuma de alta densidad", EstadoDeUso.NUEVO,
            IMG_FRAZADAS, "Colchones embalados para entrega", 190, 80, 20, 12.0),
        new Foto(IMG_FRAZADAS, "Colchones nuevos recibidos en Belgrano"), 18);

    sembrarEntregaCompleta(ph1, eb3, "Leche larga vida para desayunos del hogar",
        "Leche descremada larga vida para adultos mayores", null, 60, 60,
        bienPerecedero(subLeche, "Packs de leche larga vida descremada x 1L", 5, IMG_LECHE,
            "Leche larga vida para desayunos", 10, 10, 20, 1.0),
        new Foto(IMG_LECHE, "Leche recibida en Hogar de Día Esperanza"), 27);

    sembrarEntregaCompleta(ph4, eb3, "Infusiones de té negro para meriendas",
        "Cajas de té negro en saquitos para tardes del hogar", null, 35, 35,
        bienPerecedero(subTeNegro, "Cajas de té negro x 50 saquitos", 14, IMG_YERBA,
            "Cajas de infusiones y té", 15, 9, 8, 0.2),
        new Foto(IMG_YERBA, "Infusiones entregadas en el hogar de día"), 35);

    sembrarEntregaCompleta(pj3, eb3, "Insumos de higiene y cuidado personal",
        "Pañales para adultos y artículos de cuidado diario", null, 50, 50,
        bienGenerico(subPanales, "Paquetes de pañales descartables anatómicos",
            IMG_HIGIENE, "Paquetes de pañales e higiene personal", 35, 25, 18, 1.2),
        new Foto(IMG_HIGIENE, "Pañales e insumos de higiene recibidos"), 48);

    sembrarEntregaCompleta(pj4, eb3, "Sillas ergonómicas para talleres recreativos",
        "Sillas resistentes para actividades de taller", null, 15, 15,
        bienUtilizable(subSillas, "Sillas de madera con respaldo alto", EstadoDeUso.NUEVO,
            IMG_SILLAS, "Sillas listas para salón de talleres", 45, 45, 85, 4.5),
        new Foto(IMG_SILLAS, "Sillas ubicadas en sala de actividades del hogar"), 58);

    // --- eb4: Merendero El Progreso (EXACTAMENTE 1 entrega -> Sub-atendida + Landing Top 3!) ---
    sembrarEntregaCompleta(
        ph1, eb4,
        "Colecta vuelta al cole de mochilas y kits escolares para Flores",
        "Mochilas escolares para niños y niñas del apoyo escolar",
        null, 110, 110,
        bienGenerico(subMochilas, "Mochilas escolares reforzadas con cartuchera",
            IMG_UTILES, "Mochilas y útiles escolares listos para entregar", 35, 28, 14, 0.7),
        new Foto(IMG_UTILES, "Mochilas y útiles escolares recibidos en Merendero El Progreso"),
        7
    );

    // --- eb5: Fundación Manos Solidarias -> 0 entregas históricas (máxima prioridad Matchmaking) ---

    // =========================================================================
    // 4. DONACIONES EN ASIGNACION_REALIZADA (4 donaciones listas para Flujo 5 Logística)
    // =========================================================================
    Necesidad necAsignadaEb1 = necesidadRepository.save(new Necesidad(
        subPanales, "Pañales descartables para bebés de familias del barrio", Periodo.MENSUAL, 80, eb1));
    sembrarDonacionAsignada(pj3, "Donación empresarial de artículos de higiene infantil",
        bienGenerico(subPanales, "Paquetes de pañales descartables talle G x 36 u.",
            IMG_HIGIENE, "Paquetes de pañales en depósito", 34, 24, 16, 1.1),
        50, necAsignadaEb1, 2);

    Necesidad necAsignadaEb3 = necesidadRepository.save(new Necesidad(
        subFrazadas, "Frazadas adicionales para sala de descanso de invierno", null, 25, eb3));
    sembrarDonacionAsignada(ph4, "Aporte de frazadas polares para adultos mayores",
        bienUtilizable(subFrazadas, "Frazadas de polar antialérgicas 1 plaza", EstadoDeUso.NUEVO,
            IMG_FRAZADAS, "Frazadas polares listas para despacho", 38, 28, 14, 1.3),
        20, necAsignadaEb3, 2);

    Necesidad necAsignadaEb5 = necesidadRepository.save(new Necesidad(
        subSillas, "Sillas para sala de atención y entrega comunitaria en San Telmo", null, 12, eb5));
    sembrarDonacionAsignada(pj4, "Donación de sillas de madera para la fundación",
        bienUtilizable(subSillas, "Sillas de madera lustrada para salón", EstadoDeUso.NUEVO,
            IMG_SILLAS, "Sillas de madera en depósito UTN", 45, 45, 85, 4.3),
        8, necAsignadaEb5, 1);

    Necesidad necAsignadaEb4 = necesidadRepository.save(new Necesidad(
        subPanLactal, "Pan lactal para meriendas escolares de la semana", Periodo.SEMANAL, 60, eb4));
    sembrarDonacionAsignada(pj5, "Lote de pan lactal fresco para merendero infantil",
        bienPerecedero(subPanLactal, "Pan lactal blanco fresco x 500g", 2, IMG_PANIFICADOS,
            "Cajones de pan lactal listos para ruteo", 28, 12, 12, 0.5),
        45, necAsignadaEb4, 1);

    // =========================================================================
    // 5. DONACIONES EN ENTREGA_FALLIDA (1) Y VENCIDA (1) (Cobertura total de filtros Admin)
    // =========================================================================
    Necesidad necFallidaEb3 = necesidadRepository.save(new Necesidad(
        subGalletitas, "Galletitas de agua sin sal para meriendas del hogar", null, 30, eb3));
    sembrarDonacionEntregaFallida(pj3, "Envío de galletitas de agua para el hogar de día",
        bienPerecedero(subGalletitas, "Paquetes de galletitas de agua sin sal x 300g", 6, IMG_PANIFICADOS,
            "Cajas de galletitas devueltas a depósito", 22, 12, 8, 0.35),
        24, necFallidaEb3, 6);

    sembrarDonacionVencida(ph3, "Lote de leche refrigerada con vencimiento próximo",
        bienPerecederoConFecha(subLeche, "Packs de leche entera x 1L (lote vencido)",
            LocalDate.now().minusDays(4), IMG_LECHE,
            "Lote retirado de stock por vencimiento", 10, 10, 20, 1.0),
        15, 20);

    // =========================================================================
    // 6. STOCK VARIADO EN_DEPOSITO + NECESIDADES ACTIVAS (Flujo 4 Matchmaking)
    // =========================================================================
    registrarLoteEnDeposito(ph1, "Donación mensual de lácteos para comedores", 2,
        bienPerecedero(subLeche, "Leche larga vida entera x 1L", 4, IMG_LECHE,
            "Packs de leche larga vida en estantería del depósito", 10, 10, 20, 1.0), 30);

    registrarLoteEnDeposito(ph3, "Aporte vecinal de pastas secas", 2,
        bienPerecedero(subFideos, "Paquetes de fideos secos spaghetti x 500g", 9, IMG_FIDEOS,
            "Paquetes de fideos secos en caja solidaria", 26, 8, 5, 0.5), 60);

    registrarLoteEnDeposito(ph4, "Colecta barrial de yerba mate", 3,
        bienPerecedero(subYerba, "Paquetes de yerba mate con palo x 500g", 8, IMG_YERBA,
            "Paquetes de yerba mate recibidos en depósito", 18, 10, 8, 0.5), 25);

    registrarLoteEnDeposito(pj1, "Donación mayorista de conservas vegetales", 1,
        bienPerecedero(subTomateLata, "Latas de tomate triturado x 400g", 16, IMG_ENLATADOS,
            "Conservas de tomate clasificadas en depósito", 8, 8, 11, 0.45), 40);

    registrarLoteEnDeposito(pj2, "Lote de indumentaria infantil nueva de temporada", 3,
        bienUtilizable(subRopaInfantil, "Remeras y pantalones de algodón infantil", EstadoDeUso.NUEVO,
            IMG_ROPA_INFANTIL, "Ropa infantil doblada por talle en depósito", 30, 22, 6, 0.35), 35);

    registrarLoteEnDeposito(pj2, "Stock de camperas de abrigo para campaña invernal", 2,
        bienUtilizable(subCamperas, "Camperas rompeviento con abrigo térmico", EstadoDeUso.NUEVO,
            IMG_CAMPERAS, "Camperas de abrigo listas para asignar", 42, 32, 12, 0.9), 25);

    registrarLoteEnDeposito(pj3, "Insumos de limpieza general para comedores", 4,
        bienGenerico(subDetergente, "Detergente líquido concentrado x 750ml",
            IMG_LIMPIEZA, "Cajón con productos de limpieza en depósito", 9, 9, 25, 0.8), 30);

    registrarLoteEnDeposito(pj4, "Sillas de comedor listas para asignar", 1,
        bienUtilizable(subSillas, "Sillas de madera maciza para comedor comunitario", EstadoDeUso.USADO,
            IMG_SILLAS, "Sillas de madera revisadas en depósito", 45, 45, 85, 4.2), 10);

    registrarLoteEnDeposito(pj5, "Bolsas de harina de trigo para cocinas barriales", 2,
        bienPerecedero(subHarina, "Harina de trigo 0000 en bolsas de 1kg", 7, IMG_HARINA,
            "Bolsas de harina de trigo en depósito", 20, 12, 9, 1.0), 40);

    registrarLoteEnDeposito(ph1, "Cuadernos tapa dura para apoyo escolar", 3,
        bienGenerico(subCuadernos, "Cuadernos espiralados rayados x 100 hojas",
            IMG_UTILES, "Cuadernos y útiles escolares en depósito", 24, 18, 2, 0.4), 50);

    // Necesidades pendientes variadas en eb1..eb5 para matchmaking rico en múltiples rubros
    necesidadRepository.saveAll(List.of(
        new Necesidad(subLeche, "Refuerzo de leche larga vida para meriendas comunitarias", null, 30, eb5),
        new Necesidad(subLeche, "Leche larga vida para desayunos infantiles", Periodo.SEMANAL, 40, eb4),
        new Necesidad(subFideos, "Fideos secos para almuerzos solidarios de fin de semana", Periodo.SEMANAL, 60, eb5),
        new Necesidad(subFideos, "Paquetes de fideos secos para viandas familiares", null, 50, eb2),
        new Necesidad(subYerba, "Yerba mate para desayunos comunitarios de invierno", Periodo.MENSUAL, 25, eb5),
        new Necesidad(subTomateLata, "Tomate en lata para salsas y guisos del comedor", null, 40, eb1),
        new Necesidad(subTomateLata, "Conservas de tomate para cocina comunitaria", Periodo.MENSUAL, 35, eb4),
        new Necesidad(subRopaInfantil, "Ropa infantil de abrigo y media estación", null, 35, eb4),
        new Necesidad(subCamperas, "Camperas de abrigo para campaña de invierno barrial", null, 25, eb5),
        new Necesidad(subCamperas, "Camperas térmicas para familias asistidas", null, 20, eb3),
        new Necesidad(subDetergente, "Detergente para limpieza diaria de cocina", Periodo.MENSUAL, 30, eb2),
        new Necesidad(subSillas, "Sillas de madera para mesas del comedor comunitario", null, 10, eb5),
        new Necesidad(subHarina, "Harina de trigo para pan casero y meriendas", Periodo.SEMANAL, 40, eb4),
        new Necesidad(subCuadernos, "Cuadernos escolares para taller de apoyo primario", null, 50, eb4),
        new Necesidad(subCuadernos, "Cuadernos para talleres de alfabetización", null, 40, eb5)
    ));

    // =========================================================================
    // 7. ESCENARIOS ESPECIALES DE MATCHMAKING (Disjunto Arroz + Sin demanda Yogurt)
    // =========================================================================
    sembrarEscenarioSinCombinacion(subArroz, pj1, entidades);
    sembrarDonacionSinNecesidadesActivas(subYogurt, ph1);

    log.info("Seed de donaciones y entidades finalizado | entidades={} donaciones={} necesidades={}",
        entidadBeneficiariaRepository.count(), donacionSegmentadaRepository.count(), necesidadRepository.count());
  }

  private Subcategoria obtenerSubcategoria(String nombre) {
    return subcategoriaRepository.findByNombreIgnoreCase(nombre)
        .orElseThrow(() -> new IllegalStateException("No se encontró la subcategoría " + nombre));
  }

  private Bien bienPerecedero(Subcategoria sub, String descripcion, int mesesVencimiento,
                              String fotoUrl, String fotoDesc,
                              double largo, double ancho, double alto, double pesoKg) {
    return bienPerecederoConFecha(sub, descripcion, LocalDate.now().plusMonths(mesesVencimiento),
        fotoUrl, fotoDesc, largo, ancho, alto, pesoKg);
  }

  private Bien bienPerecederoConFecha(Subcategoria sub, String descripcion, LocalDate vencimiento,
                                      String fotoUrl, String fotoDesc,
                                      double largo, double ancho, double alto, double pesoKg) {
    return new Bien(
        sub, descripcion, vencimiento, null,
        new Foto(fotoUrl, fotoDesc),
        new Medida(largo, Unidad.CENTIMETROS),
        new Medida(ancho, Unidad.CENTIMETROS),
        new Medida(alto, Unidad.CENTIMETROS),
        new Medida(pesoKg, Unidad.KILOGRAMOS)
    );
  }

  private Bien bienUtilizable(Subcategoria sub, String descripcion, EstadoDeUso estadoDeUso,
                              String fotoUrl, String fotoDesc,
                              double largo, double ancho, double alto, double pesoKg) {
    return new Bien(
        sub, descripcion, null, estadoDeUso,
        new Foto(fotoUrl, fotoDesc),
        new Medida(largo, Unidad.CENTIMETROS),
        new Medida(ancho, Unidad.CENTIMETROS),
        new Medida(alto, Unidad.CENTIMETROS),
        new Medida(pesoKg, Unidad.KILOGRAMOS)
    );
  }

  private Bien bienGenerico(Subcategoria sub, String descripcion,
                            String fotoUrl, String fotoDesc,
                            double largo, double ancho, double alto, double pesoKg) {
    return new Bien(
        sub, descripcion, null, null,
        new Foto(fotoUrl, fotoDesc),
        new Medida(largo, Unidad.CENTIMETROS),
        new Medida(ancho, Unidad.CENTIMETROS),
        new Medida(alto, Unidad.CENTIMETROS),
        new Medida(pesoKg, Unidad.KILOGRAMOS)
    );
  }

  private LoteDeDonacion crearLote(Object donante, String descripcion, ItemBien item, int diasAtras) {
    LoteDeDonacion lote = (donante instanceof PersonaHumana ph)
        ? new LoteDeDonacion(ph, descripcion, List.of(item))
        : new LoteDeDonacion((PersonaJuridica) donante, descripcion, List.of(item));
    lote.setFechaRegistro(LocalDateTime.now().minusDays(diasAtras));
    return loteRepository.saveAndFlush(lote);
  }

  private DonacionSegmentada sembrarDonacionEnTraslado(
      Object donante, String descLote, Bien bien, int cantidad, Necesidad necesidad, int diasAtras) {
    LoteDeDonacion lote = crearLote(donante, descLote, new ItemBien(bien, cantidad), diasAtras + 2);
    DonacionSegmentada donacion = segmentador.segmentarCarga(lote).getFirst();
    ajustarFechaEstadoActual(donacion, LocalDateTime.now().minusDays(diasAtras + 2));

    donacion.asignarA(necesidad);
    necesidad.registrarProgreso(donacion.obtenerCantidadTotal());
    ajustarTransicion(donacion, LocalDateTime.now().minusDays(diasAtras + 1));

    donacion.cambiarEstado(EstadoDonacion.LISTA_PARA_ENTREGAR, "Incluida en la hoja de ruta del camión IJ789KL");
    ajustarTransicion(donacion, LocalDateTime.now().minusDays(diasAtras).minusHours(4));

    donacion.cambiarEstado(EstadoDonacion.EN_TRASLADO, "Camión IJ789KL en viaje hacia la entidad beneficiaria");
    ajustarTransicion(donacion, LocalDateTime.now().minusHours(2));

    necesidadRepository.saveAndFlush(necesidad);
    return donacionSegmentadaRepository.saveAndFlush(donacion);
  }

  private void sembrarEntregaCompleta(
      Object donante, EntidadBeneficiaria destino, String descLote, String descNecesidad,
      Periodo periodo, int objetivo, int cantidadEntregada, Bien bien, Foto fotoEntrega, int diasAtras) {
    Necesidad necesidad = new Necesidad(bien.getSubcategoria(), descNecesidad, periodo, objetivo, destino);
    necesidad.setFechaInicio(LocalDate.now().minusDays(diasAtras + 5));
    if (periodo != null) {
      necesidad.setFechaVencimiento(periodo.sumarPeriodo(necesidad.getFechaInicio()));
    }
    necesidadRepository.save(necesidad);
    sembrarEntregaSobreNecesidadExistente(donante, necesidad, descLote, bien, cantidadEntregada, fotoEntrega, diasAtras);
  }

  private void sembrarEntregaSobreNecesidadExistente(
      Object donante, Necesidad necesidad, String descLote, Bien bien, int cantidad, Foto fotoEntrega, int diasAtras) {
    LoteDeDonacion lote = crearLote(donante, descLote, new ItemBien(bien, cantidad), diasAtras + 3);
    DonacionSegmentada donacion = segmentador.segmentarCarga(lote).getFirst();
    ajustarFechaEstadoActual(donacion, LocalDateTime.now().minusDays(diasAtras + 3));

    donacion.asignarA(necesidad);
    necesidad.registrarProgreso(donacion.obtenerCantidadTotal());
    ajustarTransicion(donacion, LocalDateTime.now().minusDays(diasAtras + 2));

    donacion.cambiarEstado(EstadoDonacion.LISTA_PARA_ENTREGAR, "Preparada para despacho en depósito UTN");
    ajustarTransicion(donacion, LocalDateTime.now().minusDays(diasAtras + 1));

    donacion.cambiarEstado(EstadoDonacion.EN_TRASLADO, "En viaje hacia la entidad beneficiaria");
    ajustarTransicion(donacion, LocalDateTime.now().minusDays(diasAtras).minusHours(3));

    donacion.cambiarEstado(EstadoDonacion.ENTREGADA, "Recepción confirmada por la entidad beneficiaria");
    ajustarTransicion(donacion, LocalDateTime.now().minusDays(diasAtras));
    if (fotoEntrega != null) {
      donacion.setFoto(fotoEntrega);
    }

    if (necesidad.estaSatisfecha()) {
      necesidad.setFechaFinal(LocalDate.now().minusDays(diasAtras));
    }
    necesidadRepository.save(necesidad);
    donacionSegmentadaRepository.save(donacion);
  }

  private void sembrarDonacionAsignada(
      Object donante, String descLote, Bien bien, int cantidad, Necesidad necesidad, int diasAtras) {
    LoteDeDonacion lote = crearLote(donante, descLote, new ItemBien(bien, cantidad), diasAtras + 1);
    DonacionSegmentada donacion = segmentador.segmentarCarga(lote).getFirst();
    ajustarFechaEstadoActual(donacion, LocalDateTime.now().minusDays(diasAtras + 1));

    donacion.asignarA(necesidad);
    necesidad.registrarProgreso(donacion.obtenerCantidadTotal());
    ajustarTransicion(donacion, LocalDateTime.now().minusDays(diasAtras));

    necesidadRepository.save(necesidad);
    donacionSegmentadaRepository.save(donacion);
  }

  private void sembrarDonacionEntregaFallida(
      Object donante, String descLote, Bien bien, int cantidad, Necesidad necesidad, int diasAtras) {
    LoteDeDonacion lote = crearLote(donante, descLote, new ItemBien(bien, cantidad), diasAtras + 3);
    DonacionSegmentada donacion = segmentador.segmentarCarga(lote).getFirst();
    ajustarFechaEstadoActual(donacion, LocalDateTime.now().minusDays(diasAtras + 3));

    donacion.asignarA(necesidad);
    ajustarTransicion(donacion, LocalDateTime.now().minusDays(diasAtras + 2));

    donacion.cambiarEstado(EstadoDonacion.LISTA_PARA_ENTREGAR, "Despachada en ruta programada");
    ajustarTransicion(donacion, LocalDateTime.now().minusDays(diasAtras + 1));

    donacion.cambiarEstado(EstadoDonacion.EN_TRASLADO, "En camino hacia la sede de la entidad");
    ajustarTransicion(donacion, LocalDateTime.now().minusDays(diasAtras).minusHours(4));

    donacion.cambiarEstado(EstadoDonacion.ENTREGA_FALLIDA,
        "Sede cerrada al horario pactado; pendiente de reingreso a depósito");
    ajustarTransicion(donacion, LocalDateTime.now().minusDays(diasAtras));

    donacionSegmentadaRepository.save(donacion);
  }

  private void sembrarDonacionVencida(Object donante, String descLote, Bien bien, int cantidad, int diasAtras) {
    LoteDeDonacion lote = crearLote(donante, descLote, new ItemBien(bien, cantidad), diasAtras);
    DonacionSegmentada donacion = segmentador.segmentarCarga(lote).getFirst();
    ajustarFechaEstadoActual(donacion, LocalDateTime.now().minusDays(diasAtras));

    donacion.cambiarEstado(EstadoDonacion.VENCIDA, "Lote retirado de depósito por fecha de vencimiento superada");
    ajustarTransicion(donacion, LocalDateTime.now().minusDays(3));

    donacionSegmentadaRepository.save(donacion);
  }

  private void registrarLoteEnDeposito(Object donante, String descLote, int diasAtras, Bien bien, int cantidad) {
    LoteDeDonacion lote = crearLote(donante, descLote, new ItemBien(bien, cantidad), diasAtras);
    List<DonacionSegmentada> segmentadas = segmentador.segmentarCarga(lote);
    for (DonacionSegmentada d : segmentadas) {
      ajustarFechaEstadoActual(d, LocalDateTime.now().minusDays(diasAtras));
    }
    donacionSegmentadaRepository.saveAll(segmentadas);
  }

  private void ajustarFechaEstadoActual(DonacionSegmentada donacion, LocalDateTime fecha) {
    donacion.estadoActual().setFechaDeRegistro(fecha);
  }

  private void ajustarTransicion(DonacionSegmentada donacion, LocalDateTime fecha) {
    List<RegistroEstadoDonacion> historial = donacion.getHistorialEstadosDonacion();
    if (historial.size() >= 2) {
      historial.get(historial.size() - 2).setFechaDeFinalizacion(fecha);
    }
    historial.getLast().setFechaDeRegistro(fecha);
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
    int[] objetivosSemanticos = {10, 10, 11, 11, 12, 10, 11, 12, 10, 11};

    List<Necesidad> necesidadesArroz = new ArrayList<>(20);
    for (int i = 0; i < 10; i++) {
      EntidadBeneficiaria entidadAtendida = entidades.get(i % 3); // eb1, eb2, eb3
      necesidadesArroz.add(new Necesidad(
          subArroz, descripcionesSemanticas[i], null, objetivosSemanticos[i], entidadAtendida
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
    int[] objetivosSubatendidos = {250, 280, 300, 320, 350, 360, 380, 400, 420, 450};

    for (int i = 0; i < 10; i++) {
      EntidadBeneficiaria entidadSubatendida = (i < 5) ? entidades.get(4) : entidades.get(3); // eb5 y eb4
      necesidadesArroz.add(new Necesidad(
          subArroz, descripcionesSubatendidas[i], Periodo.MENSUAL, objetivosSubatendidos[i], entidadSubatendida
      ));
    }

    necesidadRepository.saveAll(necesidadesArroz);

    Bien bienArroz = bienPerecedero(
        subArroz, "Arroz largo fino paquete x 1kg", 8, IMG_ARROZ,
        "Bolsas de arroz largo fino listas en depósito", 20, 15, 10, 1.0
    );
    registrarLoteEnDeposito(donante, "Donación especial de granos para comedores", 1, bienArroz, 10);
  }

  private void sembrarDonacionSinNecesidadesActivas(Subcategoria subYogurt, PersonaHumana donante) {
    Bien bienYogurt = bienPerecederoConFecha(
        subYogurt, "Yogurt bebible entero pack refrigerado", LocalDate.now().plusWeeks(3),
        IMG_YOGURT, "Yogurt refrigerado disponible en depósito", 12, 12, 22, 1.0
    );
    registrarLoteEnDeposito(donante, "Donación de yogures refrigerados sin solicitudes activas", 1, bienYogurt, 12);
  }

  private PersonaHumana crearPersonaHumana(DatosHumano datos) {
    Documento dni = new Documento(TipoDocumento.DNI, datos.dni());
    Ubicacion ubicacion = new Ubicacion(datos.latitud(), datos.longitud());
    Direccion direccionDonante = new Direccion(ubicacion, datos.calle(), datos.altura(), "CABA", "Buenos Aires", "Argentina");
    MedioContacto emailContacto = new MedioContacto(datos.email(), TipoMedioContacto.CORREO, true);

    return new PersonaHumana(
        datos.nombre(),
        datos.apellido(),
        datos.fechaNacimiento(),
        dni,
        datos.genero(),
        direccionDonante,
        List.of(emailContacto)
    );
  }

  private PersonaJuridica crearPersonaJuridica(DatosJuridica datos) {
    Documento cuit = new Documento(TipoDocumento.CUIT, datos.cuit());
    Ubicacion ubicacion = new Ubicacion(datos.latitud(), datos.longitud());
    Direccion direccionJuridica = new Direccion(ubicacion, datos.calle(), datos.altura(), "CABA", "Buenos Aires", "Argentina");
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
    Foto foto = new Foto(datos.fotoUrl(), datos.fotoDescripcion());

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
