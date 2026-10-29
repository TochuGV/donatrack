package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.constants.ColumnasCSV;
import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ImportacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaImportadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaImportadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.mappers.ImportacionMapper;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
@Slf4j
public class ImportacionServiceImpl implements ImportacionService {

  private final ImportacionRepository repository;
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final Importador importador;
  private final PersonaHumanaMapper mapperHumana;
  private final PersonaJuridicaMapper mapperJuridica;
  private final ImportacionMapper mapper;

  @Override
  public ImportacionResponse importar(MultipartFile archivo) {
    if (archivo == null || archivo.isEmpty()) {
      throw new IllegalArgumentException("El archivo CSV no puede estar vacío.");
    }
    try (InputStream is = archivo.getInputStream()) { // Flujo de bytes del archivo en si
      return this.procesarStream(is);
    } catch (Exception e) {
      log.error("Error al procesar el archivo CSV", e);
      throw new RuntimeException("Error al procesar el archivo CSV: " + e.getMessage(), e);
    }
  }

  private ImportacionResponse procesarStream(InputStream is) {
    Importacion importacion = new Importacion();
    int numeroFila = 2; // Empieza en 2 porque la 1 es el encabezado

    try (CSVParser records = importador.importar(is)) {
      for (CSVRecord record : records) {
        try {
          this.procesarRecord(record, importacion);
          importacion.registrarExito();
        } catch (Exception e) {
          log.error("Error en la fila " + numeroFila + ": " + e.getMessage());
          importacion.registrarFallo();
        }
        numeroFila++;
      }
    } catch (Exception e) {
      log.error("Error al parsear registros CSV", e);
      throw new RuntimeException("Error al parsear el archivo CSV.", e);
    }

    return this.mapper.toResponse(this.repository.save(importacion));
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
    List<MedioContactoHumanoDTO> contactosHumanos = new ArrayList<>();
    String email = record.isMapped(ColumnasCSV.EMAIL) && record.get(ColumnasCSV.EMAIL) != null 
        ? record.get(ColumnasCSV.EMAIL).trim() : "";
    String telefono = record.isMapped(ColumnasCSV.TELEFONO) && record.get(ColumnasCSV.TELEFONO) != null 
        ? record.get(ColumnasCSV.TELEFONO).trim() : "";

    if (!email.isBlank()) {
      contactosHumanos.add(new MedioContactoHumanoDTO("CORREO", email, true));
    }
    if (!telefono.isBlank()) {
      contactosHumanos.add(new MedioContactoHumanoDTO("WHATSAPP", telefono, false));
      contactosHumanos.add(new MedioContactoHumanoDTO("SMS", telefono, false));
    }

    String[] nombreCompleto = this.separarNombreYApellido(record.get(ColumnasCSV.NOMBRE_RAZON_SOCIAL).trim());
    String nombre = nombreCompleto[0];
    String apellido = nombreCompleto[1];

    PersonaHumanaImportadaRequest humanaDTO = new PersonaHumanaImportadaRequest(
      nombre,
      apellido,
      documento,
      contactosHumanos
    );
    PersonaHumana personaHumana = this.mapperHumana.toEntityImportada(this.personaHumanaService.procesarDonanteImportado(humanaDTO));
    importacion.agregarHumana(personaHumana);
  }

  private void procesarJuridica(Importacion importacion, CSVRecord record, DocumentoDTO documento) {
    String razonSocial = record.get(ColumnasCSV.NOMBRE_RAZON_SOCIAL).trim();

    List<MedioContactoDTO> contactosJuridicos = new ArrayList<>();
    String email = record.isMapped(ColumnasCSV.EMAIL) && record.get(ColumnasCSV.EMAIL) != null 
        ? record.get(ColumnasCSV.EMAIL).trim() : "";
    String telefono = record.isMapped(ColumnasCSV.TELEFONO) && record.get(ColumnasCSV.TELEFONO) != null 
        ? record.get(ColumnasCSV.TELEFONO).trim() : "";

    if (!email.isBlank()) {
      contactosJuridicos.add(new MedioContactoDTO("CORREO", email));
    }
    if (!telefono.isBlank()) {
      contactosJuridicos.add(new MedioContactoDTO("WHATSAPP", telefono));
      contactosJuridicos.add(new MedioContactoDTO("SMS", telefono));
    }

    PersonaJuridicaImportadaRequest juridicaDTO = new PersonaJuridicaImportadaRequest(
      razonSocial,
      documento,
      contactosJuridicos
    );
    PersonaJuridica personaJuridica = this.mapperJuridica.toEntityImportada(this.personaJuridicaService.procesarDonanteImportado(juridicaDTO));
    importacion.agregarJuridica(personaJuridica);
  }

  private String[] separarNombreYApellido(String nombreCompleto) { // Aclaracion: Solo anda con 1 nombre y 1 apellido (KISS)
    String[] partes = nombreCompleto.split("\\s+");
    return new String[]{partes[0], partes[1]};
  }
}
