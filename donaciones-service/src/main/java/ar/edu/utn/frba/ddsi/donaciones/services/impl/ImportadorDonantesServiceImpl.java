package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.constants.ColumnasCSV;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DonanteImportDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.ImportadorDonantesService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import java.io.FileReader;
import java.io.Reader;
import java.util.List;

@Service
public class ImportadorDonantesServiceImpl implements ImportadorDonantesService {

  private final PersonaDonanteService personaDonanteService;

  public ImportadorDonantesServiceImpl(PersonaDonanteService personaDonanteService) {
    this.personaDonanteService = personaDonanteService;
  }

  @Override // TODO: Esto iria en el dominio
  public void importarDesdeRuta(String filePath) {   // reader básicamente es el encargado de leer el archivo en mi disco duro a partir de la ruta que le mando
    try (Reader reader = new FileReader(filePath)) { // Iterable != List. Iterable es "lazy" no carga 20.000 filas de golpe y reviente la ram, está diseñado para ser recorrido de a poco con un for
      Iterable<CSVRecord> records = CSVFormat.DEFAULT// Se crea una coleccion de filas con formato CSV, en donde cada columna se separa con una ','
          .builder()                                 // Abre el "modo edición" con el patron builder para poder sumar más reglas y restricciones a la lectura de filas
          .setHeader()                               // Indica que en la primera fila están los nombres de las columnas, cosas como Documento, Email, etc.
          .setSkipHeaderRecord(true)                 // Al tomar la primera fila como titulos se indica que se debe ignorar la primera fila entonces
          .build()                                   // Se cierra el "modo edicion" del patron builder y se "buildea" el objeto
          .parse(reader);                            // Se parsea con el reader, utilizando las reglas establecidas previamente

      int numeroFila = 2;                            // Empieza en 2 porque la 1 es el encabezado

      for (CSVRecord record : records) {
        try {
          DonanteImportDTO donanteDTO = this.recordToDonanteDTO(record); // De record a DTO // TODO: abstraer al service en otro metodo
          personaDonanteService.procesarDonanteImportado(donanteDTO);    // El DTO sera procesado
        }
        catch (Exception e) {
          System.err.println("Error en la fila " + numeroFila + ": " + e.getMessage()); // No revienta si te avisa que fallo y te dice donde
        }
        numeroFila++;
      }
    }
    catch (Exception e) {
      throw new RuntimeException("Error durante la importación de CSV.", e);
    }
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
