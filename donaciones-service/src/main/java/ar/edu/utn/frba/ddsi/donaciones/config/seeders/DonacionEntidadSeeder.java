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
    Subcategoria subGalletitas = obtenerSubcategoria("Galletitas de Agua");
    Subcategoria subTomateLata = obtenerSubcategoria("Tomate en lata");
    Subcategoria subArroz = obtenerSubcategoria("Arroz");
    Subcategoria subYerba = obtenerSubcategoria("Yerba mate");
    Subcategoria subRopaInfantil = obtenerSubcategoria("Ropa infantil");
    Subcategoria subZapatillasInf = obtenerSubcategoria("Zapatillas Infantiles");
    Subcategoria subCamperas = obtenerSubcategoria("Camperas");
    Subcategoria subSillas = obtenerSubcategoria("Sillas");
    Subcategoria subFrazadas = obtenerSubcategoria("Frazadas");
    Subcategoria subPanales = obtenerSubcategoria("Pañales");
    Subcategoria subDetergente = obtenerSubcategoria("Detergente");
    Subcategoria subCuadernos = obtenerSubcategoria("Cuadernos");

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
    PersonaHumana ph2 = humanos.get(1); // Lucía Fernández
    PersonaHumana ph3 = humanos.get(2); // Martín Gómez
    PersonaHumana ph4 = humanos.get(3); // Sofía Díaz
    PersonaHumana ph5 = humanos.get(4); // Nicolás Romero

    PersonaJuridica pj1 = juridicos.get(0); // Distribuidora Solidaria S.A.
    PersonaJuridica pj2 = juridicos.get(1); // Textiles del Sur S.R.L.
    PersonaJuridica pj3 = juridicos.get(2); // Supermercados Norte S.A.
    PersonaJuridica pj4 = juridicos.get(3); // Muebles La Económica S.R.L.
    PersonaJuridica pj5 = juridicos.get(4); // Panificadora Central S.A.

    EntidadBeneficiaria eb1 = entidades.get(0); // Comedor Los Piletones (4 entregas - escenarios Flujo 7)
    EntidadBeneficiaria eb2 = entidades.get(1); // Comedor San Cayetano (2 entregas)
    EntidadBeneficiaria eb3 = entidades.get(2); // Hogar de Día Esperanza (1 entrega)
    EntidadBeneficiaria eb4 = entidades.get(3); // Merendero El Progreso (0 entregas - sub-atendida)
    EntidadBeneficiaria eb5 = entidades.get(4); // Fundación Manos Solidarias (0 entregas - sub-atendida)

    // =========================================================================
    // 2. HISTORIAL MÍNIMO DE ENTREGAS (ENTREGADA) — 7 en total
    //    - Distribución: eb1=4, eb2=2, eb3=1, eb4=0, eb5=0 (Matchmaking Sub-atendidos)
    //    - Top 3 Landing Page (extraordinaria + foto entrega + mayor cantidad en 30d):
    //        #1: 180 Leche larga vida -> Comedor Los Piletones   (leche-larga-vida.webp)
    //        #2: 140 Camperas         -> Comedor San Cayetano    (camperas-abrigo.webp)
    //        #3: 110 Frazadas         -> Hogar de Día Esperanza  (frazadas-colchones.webp)
    //    - Ninguna tiene Ruta/Entrega en logística (se prueban en vivo).
    // =========================================================================

    // --- eb1: Comedor Los Piletones (4 entregas = escenarios completos de Flujo 7) ---
    // 1/4 (Landing Top 1 + Flujo 7 Extraordinaria Satisfecha 100%)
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

    // 2/4 (Flujo 7 Extraordinaria PARCIAL: 6 recibidas de 30 solicitadas -> 20%)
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

    // 3/4 (Flujo 7 Recurrente SEMANAL ACTIVA en curso: 40 de 100 paquetes de fideos secos -> 40%)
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

    // 4/4 (Flujo 7 Recurrente SEMANAL VENCIDA AYER para probar renovación automática)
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

    // --- eb2: Comedor San Cayetano (2 entregas) ---
    // 1/2 (Landing Top 2)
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

    // 2/2
    sembrarEntregaCompleta(pj1, eb2, "Fideos secos para olla comunitaria de Liniers",
            "Fideos secos tirabuzón para almuerzos de los sábados", null, 85, 85,
            bienPerecedero(subFideos, "Paquetes de fideos tirabuzón x 500g", 11, IMG_FIDEOS,
                    "Fideos secos apilados para cocina", 22, 12, 8, 0.5),
            new Foto(IMG_FIDEOS, "Fideos secos recibidos en Comedor San Cayetano"), 10);

    // --- eb3: Hogar de Día Esperanza (1 entrega -> Landing Top 3) ---
    sembrarEntregaCompleta(
            pj2, eb3,
            "Campaña de abrigo invernal para adultos mayores del hogar",
            "Frazadas abrigadas para las salas de descanso del hogar",
            null, 110, 110,
            bienUtilizable(subFrazadas, "Frazadas térmicas de lana polar 1 plaza", EstadoDeUso.NUEVO,
                    IMG_FRAZADAS, "Frazadas dobladas en depósito", 40, 30, 14, 1.4),
            new Foto(IMG_FRAZADAS, "Frazadas entregadas en Hogar de Día Esperanza"),
            7
    );

    // --- eb4: Merendero El Progreso -> 0 entregas históricas (sub-atendida) ---
    // --- eb5: Fundación Manos Solidarias -> 0 entregas históricas (sub-atendida) ---

    // =========================================================================
    // 3. DONACIONES EN ENTREGA_FALLIDA (1) Y VENCIDA (1) (Cobertura de filtros Admin)
    //    (No se siembran donaciones en ASIGNACION_REALIZADA ni EN_TRASLADO: se prueban en vivo)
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

    // --- RECUPERADAS: Las 6 donaciones que estaban en traslado/asignadas, ahora EN_DEPOSITO ---
    registrarLoteEnDeposito(ph2, "Lote recuperado de leche larga vida", 1,
            bienPerecedero(subLeche, "Packs de leche larga vida entera x 1L", 5, IMG_LECHE,
                    "Packs de leche larga vida en estantería", 10, 10, 20, 1.0), 40);

    registrarLoteEnDeposito(ph5, "Donación de calzado infantil", 2,
            bienUtilizable(subZapatillasInf, "Pares de zapatillas infantiles varios talles", EstadoDeUso.USADO,
                    IMG_ZAPATILLAS, "Zapatillas infantiles acondicionadas", 25, 15, 10, 0.6), 20);

    registrarLoteEnDeposito(pj3, "Stock de pañales descartables", 1,
            bienGenerico(subPanales, "Packs de pañales descartables talles M y G",
                    IMG_HIGIENE, "Paquetes de pañales apilados en depósito", 35, 20, 15, 0.5), 50);

    registrarLoteEnDeposito(ph4, "Campaña de abrigo polar", 3,
            bienUtilizable(subFrazadas, "Frazadas polares de 1 plaza", EstadoDeUso.NUEVO,
                    IMG_FRAZADAS, "Frazadas polares en depósito", 40, 30, 14, 1.4), 20);

    registrarLoteEnDeposito(pj4, "Sillas de madera remanentes", 2,
            bienUtilizable(subSillas, "Sillas de madera maciza", EstadoDeUso.USADO,
                    IMG_SILLAS, "Sillas de madera en depósito", 45, 45, 85, 4.2), 8);

    registrarLoteEnDeposito(pj5, "Producción de pan lactal fresco", 1,
            bienPerecedero(subPanLactal, "Paquetes de pan lactal envasado", 1, IMG_PANIFICADOS,
                    "Pan lactal fresco en depósito", 20, 10, 10, 0.4), 45);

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
            new Necesidad(subCuadernos, "Cuadernos para talleres de alfabetización", null, 40, eb5),
            // Necesidades para las recuperadas:
            new Necesidad(subZapatillasInf, "Zapatillas infantiles para escuela deportiva", null, 25, eb4),
            new Necesidad(subPanales, "Pañales para sala cuna comunitaria", Periodo.MENSUAL, 60, eb5),
            new Necesidad(subFrazadas, "Frazadas para refugio de invierno", null, 30, eb1),
            new Necesidad(subPanLactal, "Pan lactal para viandas de merienda", Periodo.SEMANAL, 50, eb2)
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