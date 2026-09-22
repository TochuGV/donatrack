package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.constants.ColumnasCSV;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.RubroDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.PersonaHumanaMapper;
import ar.edu.utn.frba.ddsi.donaciones.mappers.PersonaJuridicaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.Importacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.Importador;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.ImportacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.ImportacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaJuridicaService;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class ImportacionServiceImpl implements ImportacionService {

  private final ImportacionRepository repository;
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final Importador importador;
  private final PersonaHumanaMapper mapperHumana;
  private final PersonaJuridicaMapper mapperJuridica;

  public ImportacionServiceImpl(PersonaHumanaService personaHumanaService, PersonaJuridicaService personaJuridicaService, Importador importador, PersonaHumanaMapper mapperHumana, PersonaJuridicaMapper mapperJuridica, ImportacionRepository repository) {
    this.personaHumanaService = personaHumanaService;
    this.personaJuridicaService = personaJuridicaService;
    this.importador = importador;
    this.mapperHumana = mapperHumana;
    this.mapperJuridica = mapperJuridica;
    this.repository = repository;
  }

  @Override
  public void importar(String filePath) {
      Iterable<CSVRecord> records = importador.importarDesdeRuta(filePath);
      Importacion importacion = new Importacion();

      int numeroFila = 2; // Empieza en 2 porque la 1 es el encabezado

      for (CSVRecord record : records) {
        try {
          this.procesarRecord(record, importacion);
          importacion.registrarExito();
        }
        catch (Exception e) {
          System.err.println("Error en la fila " + numeroFila + ": " + e.getMessage());
          importacion.registrarFallo();
        }
        numeroFila++;
      }

      this.repository.save(importacion);
  }

  private void procesarRecord(CSVRecord record, Importacion importacion) {
    DocumentoDTO documento = new DocumentoDTO(
            record.get(ColumnasCSV.TIPO_DOC).trim().toUpperCase(),
            record.get(ColumnasCSV.DOCUMENTO).trim()
    );

    if (record.get(ColumnasCSV.TIPO_PERSONA).trim().equalsIgnoreCase("HUMANA")) {
      this.procesarHumana(importacion, record, documento);
    } else if (record.get(ColumnasCSV.TIPO_PERSONA).trim().equalsIgnoreCase("JURIDICA")) {
      this.procesarJuridica(importacion, record, documento);
    }
  }


  private void procesarHumana(Importacion importacion, CSVRecord record, DocumentoDTO documento) {
    List<MedioContactoHumanoDTO> contactosHumanos = List.of(
      new MedioContactoHumanoDTO("WHATSAPP", record.get(ColumnasCSV.TELEFONO).trim(), false),
      new MedioContactoHumanoDTO("CORREO", record.get(ColumnasCSV.EMAIL).trim(), false),
      new MedioContactoHumanoDTO("SMS", record.get(ColumnasCSV.TELEFONO).trim(), false)
    );
    String[] nombreCompleto = this.separarNombreYApellido(record.get(ColumnasCSV.NOMBRE_RAZON_SOCIAL).trim());
    String nombre = nombreCompleto[0];
    String apellido = nombreCompleto[1];
    PersonaHumanaCreateRequest humanaCreateDTO = new PersonaHumanaCreateRequest(
      nombre,
      apellido,
      documento,
      contactosHumanos,
      new DireccionDTO("S/D", 1, "S/D", "S/D", "S/D"),
      "OTRO",
      LocalDate.of(1900, 1, 1));
    PersonaHumana personaHumana = this.mapperHumana.toEntityImportada(this.personaHumanaService.procesarDonanteImportado(humanaCreateDTO));
    importacion.agregarHumana(personaHumana);
  }

  private void procesarJuridica(Importacion importacion, CSVRecord record, DocumentoDTO documento) {
    String razonSocial = record.get(ColumnasCSV.NOMBRE_RAZON_SOCIAL);

    List<MedioContactoDTO> contactosJuridicos = List.of(
      new MedioContactoDTO("WHATSAPP", record.get(ColumnasCSV.TELEFONO).trim()),
      new MedioContactoDTO("CORREO", record.get(ColumnasCSV.EMAIL).trim()),
      new MedioContactoDTO("SMS", record.get(ColumnasCSV.TELEFONO).trim())
    );

    PersonaJuridicaCreateRequest juridicaCreateDTO = new PersonaJuridicaCreateRequest(
      razonSocial,
      documento,
      "OTRO",
      new RubroDTO("S/D", "S/D"),
      contactosJuridicos,
      List.of(new RepresentanteDTO("S/D", "S/D", new MedioContactoDTO("SMS", "S/D"))),
      new DireccionDTO("S/D", 1, "S/D", "S/D", "S/D"));
    PersonaJuridica personaJuridica = this.mapperJuridica.toEntityImportada(this.personaJuridicaService.procesarDonanteImportado(juridicaCreateDTO));
    importacion.agregarJuridica(personaJuridica);
  }

  private String[] separarNombreYApellido(String nombreCompleto) { // Aclaracion: Solo anda con 1 nombre y 1 apellido (KISS)
    String[] partes = nombreCompleto.split("\\s+");
    return new String[]{partes[0], partes[1]};
  }
}

