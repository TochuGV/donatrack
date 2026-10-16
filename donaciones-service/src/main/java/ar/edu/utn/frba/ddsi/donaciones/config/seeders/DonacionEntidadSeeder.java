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
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.*;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@Order(2)
public class DonacionEntidadSeeder implements ApplicationRunner {

  private final EntidadBeneficiariaRepository entidadRepository;
  private final NecesidadRepository necesidadRepository;
  private final PersonaHumanaRepository personaRepository;
  private final LoteRepository loteRepository;
  private final DonacionRepository donacionSegmentadaRepository;
  private final SubcategoriaRepository subcategoriaRepository;
  private final Segmentador segmentador;

  public DonacionEntidadSeeder(
      EntidadBeneficiariaRepository entidadRepository,
      NecesidadRepository necesidadRepository,
      PersonaHumanaRepository personaRepository,
      LoteRepository loteRepository,
      DonacionRepository donacionSegmentadaRepository,
      SubcategoriaRepository subcategoriaRepository,
      Segmentador segmentador) {
    this.entidadRepository = entidadRepository;
    this.necesidadRepository = necesidadRepository;
    this.personaRepository = personaRepository;
    this.loteRepository = loteRepository;
    this.donacionSegmentadaRepository = donacionSegmentadaRepository;
    this.subcategoriaRepository = subcategoriaRepository;
    this.segmentador = segmentador;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    // Evitar duplicados si ya hay datos
    //if (entidadRepository.count() > 0) return;

    // CARGA DE SUBCATEGORÍAS
    /*Subcategoria subFideos = findSubcategoria("Fideos secos");
    Subcategoria subArroz = findSubcategoria("Arroz");
    Subcategoria subFrazadas = findSubcategoria("Frazadas");
    Subcategoria subCamperas = findSubcategoria("Camperas");
    Subcategoria subLeche = findSubcategoria("Leche");
    Subcategoria subSilla = findSubcategoria("Silla");*/

    Subcategoria subLeche = subcategoriaRepository.findById(2L)
        .orElseThrow(() -> new RuntimeException("No se encontró la subcategoría Leche larga vida"));
    Subcategoria subSilla = subcategoriaRepository.findById(45L)
        .orElseThrow(() -> new RuntimeException("No se encontró la subcategoría Silla"));

    EntidadBeneficiaria comedor = crearEntidadBeneficiaria();
    entidadRepository.save(comedor);

    Necesidad necesidad = new Necesidad(
        subLeche,
        "Necesitamos leche para el desayuno de 50 chicos",
        null, // Periodo (asumimos null por ahora)
        100,  // Cantidad objetivo
        comedor
    );
    necesidadRepository.save(necesidad);

    Necesidad necesidadSilla = new Necesidad(
        subSilla,
        "Necesitamos sillas para el comedor comunitario",
        null,
        10,
        comedor
    );
    necesidadRepository.save(necesidadSilla);

    PersonaHumana donante = personaRepository.saveAndFlush(crearPersonaHumana());
    personaRepository.save(donante);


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
        donante,
        "Donación de provisiones mensuales",
        List.of(itemLeche, itemSilla)
    );
    loteRepository.save(lote);

    List<DonacionSegmentada> donacionesSegmentadas = segmentador.segmentarCarga(lote);

    donacionSegmentadaRepository.saveAll(donacionesSegmentadas);

    System.out.println("Seeder ejecutado: Entidad, Necesidad, Donante y Lote segmentado creados con éxito.");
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
  private PersonaHumana crearPersonaHumana() {
    Documento dni = new Documento(TipoDocumento.DNI, "35123456");
    //dni.setTipo(TipoDocumento.DNI);
    //dni.setValor("35123456");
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

}