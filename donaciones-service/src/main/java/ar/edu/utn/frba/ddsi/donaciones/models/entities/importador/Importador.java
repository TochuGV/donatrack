package ar.edu.utn.frba.ddsi.donaciones.models.entities.importador;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

@Component
public class Importador {

  public CSVParser importar(InputStream inputStream) {
    try {
      Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
      return CSVFormat.DEFAULT
          .builder()
          .setHeader()
          .setSkipHeaderRecord(true)
          .build()
          .parse(reader);
    } catch (Exception e) {
      throw new RuntimeException("Error durante la importación de CSV.", e);
    }
  }
}
