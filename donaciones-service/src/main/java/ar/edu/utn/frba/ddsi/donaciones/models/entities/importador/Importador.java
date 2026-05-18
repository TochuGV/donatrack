package ar.edu.utn.frba.ddsi.donaciones.models.entities.importador;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;
import java.io.FileReader;
import java.io.Reader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class Importador {
  private final List<Importacion> historialImportaciones = new ArrayList<>();

  public Iterable<CSVRecord> importarDesdeRuta(String filePath) {   // reader básicamente es el encargado de leer el archivo en mi disco duro a partir de la ruta que le mando
    try (Reader reader = new FileReader(filePath)) {                // Iterable != List. Iterable es "lazy" no carga 20.000 filas de golpe y reviente la ram, está diseñado para ser recorrido de a poco con un for
      Iterable<CSVRecord> records = CSVFormat.DEFAULT               // Se crea una coleccion de filas con formato CSV, en donde cada columna se separa con una ','
          .builder()                                                // Abre el "modo edición" con el patron builder para poder sumar más reglas y restricciones a la lectura de filas
          .setHeader()                                              // Indica que en la primera fila están los nombres de las columnas, cosas como Documento, Email, etc.
          .setSkipHeaderRecord(true)                                // Al tomar la primera fila como titulos se indica que se debe ignorar la primera fila entonces
          .build()                                                  // Se cierra el "modo edicion" del patron builder y se "buildea" el objeto
          .parse(reader);                                           // Se parsea con el reader, utilizando las reglas establecidas previamente

      return records;
    }
    catch (Exception e) {
      throw new RuntimeException("Error durante la importación de CSV.", e);
    }
  }

  public void registrarImportacion(Importacion importacion) { this.historialImportaciones.add(importacion);}

  public List<Importacion> obtenerHistorialPorPeriodo(LocalDate inicio, LocalDate fin) {
    return this.historialImportaciones.stream()
        .filter(importacion -> !importacion.getFecha().isBefore(inicio) && !importacion.getFecha().isAfter(fin))
        .toList();
  }
}
