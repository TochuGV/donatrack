package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import java.io.FileReader;
import java.io.Reader;

@Service
public class ImportadorDonantesService {

  public void importarDesdeRuta(String filePath) {   // reader básicamente es el encargado de leer el archivo en mi disco duro a partir de la ruta que le mando
    try (Reader reader = new FileReader(filePath)) { // Iterable != List. Iterable es "lazy" no carga 20.000 filas de golpe y reviente la ram, está diseñado para ser recorrido de a poco con un for
      Iterable<CSVRecord> records = CSVFormat.DEFAULT// Se crea una coleccion de filas con formato CSV, en donde cada columna se separa con una ','
          .builder()                                 // Abre el "modo edición" con el patron builder para poder sumar más reglas y restricciones a la lectura de filas
          .setHeader()                               // Indica que en la primera fila están los nombres de las columnas, cosas como Documento, Email, etc.
          .setSkipHeaderRecord(true)                 // Al tomar la primera fila como titulos se indica que se debe ignorar la primera fila entonces
          .build()                                   // Se cierra el "modo edicion" del patron builder y se "buildea" el objeto
          .parse(reader);                            // Se parsea con el reader, utilizando las reglas establecidas previamente

      for (CSVRecord record : records) {
        PersonaDonante persona = this.extraerPersona(record);
        // TODO: Verificar si existe o no y proceder en base a eso
        // TODO: Guardar en base de datos o simularlo
      }
    } catch (Exception e) {
      throw new RuntimeException("Error durante la importación de CSV.", e);
    }
  }

  private PersonaDonante extraerPersona(CSVRecord record) {
    String tipoPersona = record.get("Tipo Persona").trim().toUpperCase();
    String tipoDoc = record.get("TipoDoc").trim(); // Creo que no hace falta, humana siempre tiene dni y jurídica cuit. Por ende, el tipo de persona ya determina el tipo documento
    String documento = record.get("Documento").trim();
    String nombre = record.get("Nombre/Razón Social").trim();
    String email = record.get("Email").trim();
    String telefono = record.get("Teléfono").trim();

    // TODO: Aca iria algun llamado a metodo de PersonaDonante para crear a la persona, pero aun no esta implementado

    return null;
  }
}
