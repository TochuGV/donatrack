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
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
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

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    PersonaHumana donanteHumano = personaHumanaRepository.saveAndFlush(crearPersonaHumana());
    donanteHumano.vincularUsuario(2L);
    personaHumanaRepository.save(donanteHumano);

    PersonaJuridica donanteJuridico = crearPersonaJuridica();
    donanteJuridico.vincularUsuario(2L);
    personaJuridicaRepository.save(donanteJuridico);

    // Evitar duplicados si ya hay datos
    if (entidadBeneficiariaRepository.count() > 0) return;

    Subcategoria subLeche = subcategoriaRepository.findById(2L)
        .orElseThrow(() -> new RuntimeException("No se encontró la subcategoría Leche larga vida"));
    Subcategoria subCamperas = subcategoriaRepository.findById(35L)
        .orElseThrow(() -> new RuntimeException("No se encontró la subcategoría Camperas"));
    Subcategoria subSilla = subcategoriaRepository.findById(45L)
        .orElseThrow(() -> new RuntimeException("No se encontró la subcategoría Sillas"));

    EntidadBeneficiaria comedor = crearEntidadBeneficiaria();
    comedor.vincularUsuario(4L);
    entidadBeneficiariaRepository.save(comedor);

    Necesidad necesidad = new Necesidad(
        subLeche,
        "Necesitamos leche para el desayuno de 50 chicos",
        null, // Extraordinaria (periodo null)
        100,  // Cantidad objetivo
        comedor
    );
    necesidadRepository.save(necesidad);

    Necesidad necesidadCamperas = new Necesidad(
        subCamperas,
        "Abrigo de invierno urgente para las familias del comedor",
        null, // Extraordinaria (periodo null)
        60,
        comedor
    );
    necesidadRepository.save(necesidadCamperas);

    Necesidad necesidadSilla = new Necesidad(
        subSilla,
        "Necesitamos sillas para el comedor comunitario",
        null,
        10,
        comedor
    );
    necesidadRepository.save(necesidadSilla);

    // Lote 1: En depósito (sin entregar)
    Bien bienLeche = new Bien(
        subLeche,
        "Leche entera La Serenisima",
        LocalDate.now().plusMonths(3), // Vence en 3 meses
        null,
        null,
        new Medida(10.0, Unidad.CENTIMETROS), new Medida(10.0, Unidad.CENTIMETROS), new Medida(20.0, Unidad.CENTIMETROS), // Dimensiones
        new Medida(1.0, Unidad.KILOGRAMOS) // Peso
    );
    ItemBien itemLeche = new ItemBien(bienLeche, 1);

    Bien bienSilla = new Bien(
        subSilla,
        "Sillas de Madera",
        null,
        EstadoDeUso.USADO,
        null,
        new Medida(5.0, Unidad.CENTIMETROS), new Medida(15.0, Unidad.CENTIMETROS), new Medida(5.0, Unidad.CENTIMETROS),
        new Medida(0.5, Unidad.KILOGRAMOS)
    );
    ItemBien itemSilla = new ItemBien(bienSilla, 2);

    LoteDeDonacion lote = new LoteDeDonacion(
        donanteHumano,
        "Donación de provisiones mensuales",
        List.of(itemLeche, itemSilla)
    );
    loteRepository.save(lote);

    List<DonacionSegmentada> donacionesSegmentadas = segmentador.segmentarCarga(lote);
    donacionSegmentadaRepository.saveAll(donacionesSegmentadas);

    // Lote 2: 3 donaciones ya ENTREGADAS de un mismo lote (2 con foto y 1 sin foto)
    // 1) Con foto cargada en el bien (depósito)
    Bien bienLecheEntregada = new Bien(
        subLeche,
        "Packs de leche larga vida entera",
        LocalDate.now().plusMonths(5),
        null,
        new Foto("/images/cards/comedor.jpeg", "Pallets de leche larga vida en depósito"),
        new Medida(10.0, Unidad.CENTIMETROS), new Medida(10.0, Unidad.CENTIMETROS), new Medida(20.0, Unidad.CENTIMETROS),
        new Medida(1.0, Unidad.KILOGRAMOS)
    );
    ItemBien itemLecheEntregada = new ItemBien(bienLecheEntregada, 100);

    // 2) Sin foto en el bien, pero recibirá foto de entrega confirmada en DonacionSegmentada
    Bien bienCamperasEntregadas = new Bien(
        subCamperas,
        "Camperas térmicas de abrigo",
        null,
        EstadoDeUso.NUEVO,
        null,
        new Medida(40.0, Unidad.CENTIMETROS), new Medida(30.0, Unidad.CENTIMETROS), new Medida(15.0, Unidad.CENTIMETROS),
        new Medida(1.0, Unidad.KILOGRAMOS)
    );
    ItemBien itemCamperasEntregadas = new ItemBien(bienCamperasEntregadas, 60);

    // 3) Sin foto ni en el bien ni en la entrega
    Bien bienSillasEntregadas = new Bien(
        subSilla,
        "Sillas reforzadas para comedor",
        null,
        EstadoDeUso.NUEVO,
        null,
        new Medida(45.0, Unidad.CENTIMETROS), new Medida(45.0, Unidad.CENTIMETROS), new Medida(80.0, Unidad.CENTIMETROS),
        new Medida(3.0, Unidad.KILOGRAMOS)
    );
    ItemBien itemSillasEntregadas = new ItemBien(bienSillasEntregadas, 10);

    LoteDeDonacion loteEntregado = new LoteDeDonacion(
        donanteHumano,
        "Refuerzo alimentario, equipamiento y campaña de invierno para el comedor",
        List.of(itemLecheEntregada, itemCamperasEntregadas, itemSillasEntregadas)
    );
    loteRepository.save(loteEntregado);

    List<DonacionSegmentada> donacionesEntregadas = segmentador.segmentarCarga(loteEntregado);
    for (DonacionSegmentada donacion : donacionesEntregadas) {
      Long subId = donacion.getSubCategoria().getId();
      if (subId.equals(subLeche.getId())) {
        donacion.asignarA(necesidad);
        necesidad.registrarProgreso(donacion.obtenerCantidadTotal());
      } else if (subId.equals(subCamperas.getId())) {
        donacion.asignarA(necesidadCamperas);
        necesidadCamperas.registrarProgreso(donacion.obtenerCantidadTotal());
      } else if (subId.equals(subSilla.getId())) {
        donacion.asignarA(necesidadSilla);
        necesidadSilla.registrarProgreso(donacion.obtenerCantidadTotal());
      }

      donacion.cambiarEstado(EstadoDonacion.LISTA_PARA_ENTREGAR, "Preparada para despacho");
      donacion.cambiarEstado(EstadoDonacion.EN_TRASLADO, "En viaje hacia la entidad beneficiaria");
      donacion.cambiarEstado(EstadoDonacion.ENTREGADA, "Recepción confirmada por la entidad beneficiaria");

      // A la donación de camperas le adjuntamos foto de recepción confirmada
      if (subId.equals(subCamperas.getId())) {
        donacion.setFoto(new Foto("/images/cards/abrigos.jpeg", "Entrega de camperas confirmada en el comedor"));
      }
    }

    necesidadRepository.saveAll(List.of(necesidad, necesidadCamperas, necesidadSilla));
    donacionSegmentadaRepository.saveAll(donacionesEntregadas);

    System.out.println("Seeder ejecutado: Entidad, Necesidades, Donante y Lotes (incluyendo 3 donaciones entregadas: 2 con foto y 1 sin foto) creados con éxito.");
  }

  private PersonaHumana crearPersonaHumana() {
    Documento dni = new Documento(TipoDocumento.DNI, "35123456");
    Ubicacion ubicacion = new Ubicacion(-34.5986, -58.4201);
    Direccion direccionDonante = new Direccion(ubicacion,"Av. Corrientes", 1234, "CABA", "Buenos Aires", "Argentina");
    MedioContacto emailContacto = new MedioContacto(null, "juan.perez@gmail.com", TipoMedioContacto.CORREO, true);
    return new PersonaHumana(
        "Juan",
        "Perez",
        LocalDate.of(1990, 5, 20),
        dni,
        Genero.MASCULINO,
        direccionDonante,
        List.of(emailContacto)
    );
  }

  private PersonaJuridica crearPersonaJuridica() {
    Documento cuit = new Documento(TipoDocumento.CUIT, "30712345678");
    Ubicacion ubicacion = new Ubicacion(-34.6037, -58.3816);
    Direccion direccionJuridica = new Direccion(ubicacion, "Av. Rivadavia", 5000, "CABA", "Buenos Aires", "Argentina");
    MedioContacto emailContacto = new MedioContacto(null, "contacto@empresa.com", TipoMedioContacto.CORREO, true);
    Rubro rubro = new Rubro("Alimentos", "Distribución de productos alimenticios");
    Representante representante = new Representante(null, "María", "Gómez", emailContacto);
    return new PersonaJuridica(
      "Distribuidora Solidaria S.A.",
      cuit,
      TipoPersonaJuridica.EMPRESA,
      rubro,
      List.of(emailContacto),
      List.of(representante),
      direccionJuridica
    );
  }

  private EntidadBeneficiaria crearEntidadBeneficiaria() {
    Ubicacion ubicacion = new Ubicacion(-34.6820, -58.4610);
    Direccion direccion = new Direccion(ubicacion, "Av. Lacarra", 3140, "CABA", "Buenos Aires", "Argentina");
    MedioContacto medioRep = new MedioContacto(null, "walterhugoelperro@gmail.com", TipoMedioContacto.CORREO, true);
    Representante representante = new Representante(null,"Ivan", "Ales", medioRep);
    Foto foto = new Foto("fotoInventada", "descripcionInventada");
    return new EntidadBeneficiaria(
      "Comedor Los Piletones",
      "Descripcion de Comedor Los Piletones",
      direccion,
      "1144556677",
      foto,
      List.of(representante)
    );
  }
}