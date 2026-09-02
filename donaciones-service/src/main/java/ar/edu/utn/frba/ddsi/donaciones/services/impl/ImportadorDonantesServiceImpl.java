package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.constants.ColumnasCSV;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.Importacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.Importador;
import ar.edu.utn.frba.ddsi.donaciones.services.ImportadorDonantesService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaJuridicaService;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ImportadorDonantesServiceImpl implements ImportadorDonantesService {

  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final Importador importador;

  public ImportadorDonantesServiceImpl(PersonaHumanaService personaHumanaService, PersonaJuridicaService personaJuridicaService, Importador importador) {
    this.personaHumanaService = personaHumanaService;
    this.personaJuridicaService = personaJuridicaService;
    this.importador = importador;
  }

  @Override
  public void importar(String filePath) {
      Iterable<CSVRecord> records = importador.importarDesdeRuta(filePath);
      Importacion importacion = new Importacion();

      int numeroFila = 2; // Empieza en 2 porque la 1 es el encabezado

      for (CSVRecord record : records) {
        try {
          this.procesarRecord(record);
          importacion.registrarExito();
        }
        catch (Exception e) {
          System.err.println("Error en la fila " + numeroFila + ": " + e.getMessage());
          importacion.registrarFallo();
        }
        numeroFila++;
      }

      importador.registrarImportacion(importacion);
  }

  private void procesarRecord(CSVRecord record) {
    DocumentoDTO documento = new DocumentoDTO(
            record.get(ColumnasCSV.TIPO_DOC).trim().toUpperCase(),
            record.get(ColumnasCSV.DOCUMENTO).trim()
    );

    List<MedioContactoHumanoDTO> contactosHumanos = List.of(
            new MedioContactoHumanoDTO("WHATSAPP", record.get(ColumnasCSV.TELEFONO).trim(), false),
            new MedioContactoHumanoDTO("CORREO", record.get(ColumnasCSV.EMAIL).trim(), false),
            new MedioContactoHumanoDTO("SMS", record.get(ColumnasCSV.TELEFONO).trim(), false)
    );

    if (record.get(ColumnasCSV.TIPO_PERSONA).trim().equalsIgnoreCase("HUMANA")) {
      String[] nombreCompleto = this.separarNombreYApellido(record.get(ColumnasCSV.NOMBRE_RAZON_SOCIAL).trim());
      String nombre = nombreCompleto[0];
      String apellido = nombreCompleto[1];
      PersonaHumanaCreateRequestDTO humanaCreateDTO = new PersonaHumanaCreateRequestDTO(
              nombre,
              apellido,
              documento,
              contactosHumanos,
              null,
              null,
              null);
      this.personaHumanaService.procesarDonanteImportado(humanaCreateDTO);
    } else if (record.get(ColumnasCSV.TIPO_PERSONA).trim().equalsIgnoreCase("JURIDICA")) {
      String razonSocial = record.get(ColumnasCSV.NOMBRE_RAZON_SOCIAL);

      List<MedioContactoDTO> contactosJuridicos = List.of(
              new MedioContactoDTO("WHATSAPP", record.get(ColumnasCSV.TELEFONO).trim()),
              new MedioContactoDTO("CORREO", record.get(ColumnasCSV.EMAIL).trim()),
              new MedioContactoDTO("SMS", record.get(ColumnasCSV.TELEFONO).trim())
      );

      PersonaJuridicaCreateRequestDTO juridicaCreateDTO = new PersonaJuridicaCreateRequestDTO(
              razonSocial,
              documento,
              null,
              null,
              contactosJuridicos,
              null,
              null);
      this.personaJuridicaService.procesarDonanteImportado(juridicaCreateDTO);
    }
  }

  private String[] separarNombreYApellido(String nombreCompleto) { // TODO: SOLO ANDA CON 1 NOMBRE Y 1 APELLIDO
    String[] partes = nombreCompleto.split("\\s+");
    return new String[]{partes[0], partes[1]};
  }
}

// TODO: Ver si es buena idea crear 'procesarPersonaHumana' y 'procesarPersonaJuridica' por separado y no usar 'if/else' gigante. Se podría utilizar un mapa.