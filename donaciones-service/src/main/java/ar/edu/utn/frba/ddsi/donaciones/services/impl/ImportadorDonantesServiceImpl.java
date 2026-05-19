package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.constants.ColumnasCSV;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DonanteImportDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.Importacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.Importador;
import ar.edu.utn.frba.ddsi.donaciones.services.ImportadorDonantesService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ImportadorDonantesServiceImpl implements ImportadorDonantesService {

  private final PersonaDonanteService personaDonanteService;
  private final Importador importador;

  public ImportadorDonantesServiceImpl(PersonaDonanteService personaDonanteService, Importador importador) {
    this.personaDonanteService = personaDonanteService;
    this.importador = importador;
  }

  @Override
  public void importar(String filePath) {
      Iterable<CSVRecord> records = importador.importarDesdeRuta(filePath);
      Importacion importacion = new Importacion();

      int numeroFila = 2; // Empieza en 2 porque la 1 es el encabezado

      for (CSVRecord record : records) {
        try {
          DonanteImportDTO donanteDTO = this.recordToDonanteDTO(record);
          personaDonanteService.procesarDonanteImportado(donanteDTO);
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

  private DonanteImportDTO recordToDonanteDTO(CSVRecord record) {
    DocumentoDTO documento = new DocumentoDTO(
            record.get(ColumnasCSV.TIPO_DOC).trim().toUpperCase(),
            record.get(ColumnasCSV.DOCUMENTO).trim()
    );

    List<MedioContactoDTO> mediosContacto = List.of(
            new MedioContactoDTO("WHATSAPP", record.get(ColumnasCSV.TELEFONO).trim()),
            new MedioContactoDTO("CORREO", record.get(ColumnasCSV.EMAIL).trim()),
            new MedioContactoDTO("SMS", record.get(ColumnasCSV.TELEFONO).trim())
    );

    return new DonanteImportDTO(
        record.get(ColumnasCSV.TIPO_PERSONA).trim().toUpperCase(),
        record.get(ColumnasCSV.NOMBRE_RAZON_SOCIAL).trim(),
        documento,
        mediosContacto
    );
  }
}
