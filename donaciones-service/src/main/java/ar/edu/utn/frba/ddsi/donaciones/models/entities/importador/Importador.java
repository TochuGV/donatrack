package ar.edu.utn.frba.ddsi.donaciones.models.entities.importador;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PushbackInputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

@Component
public class Importador {

  public CSVParser importar(InputStream inputStream) {
    try {
      InputStream sinBomStream = descartarBomSiExiste(inputStream);
      Reader reader = new InputStreamReader(sinBomStream, StandardCharsets.UTF_8);
      return CSVFormat.DEFAULT
          .builder()
          .setHeader()
          .setSkipHeaderRecord(true)
          .setIgnoreSurroundingSpaces(true)
          .setTrim(true)
          .build()
          .parse(reader);
    } catch (Exception e) {
      throw new RuntimeException("Error durante la importación de CSV.", e);
    }
  }

  private InputStream descartarBomSiExiste(InputStream inputStream) throws Exception {
    PushbackInputStream pushbackInputStream = new PushbackInputStream(inputStream, 3);
    byte[] bom = new byte[3];
    int totalRead = 0;
    while (totalRead < 3) {
      int r = pushbackInputStream.read(bom, totalRead, 3 - totalRead);
      if (r == -1) {
        break;
      }
      totalRead += r;
    }
    if (totalRead == 3 && bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF) {
      // BOM UTF-8 (0xEF, 0xBB, 0xBF) detectado y descartado
      return pushbackInputStream;
    }
    if (totalRead > 0) {
      pushbackInputStream.unread(bom, 0, totalRead);
    }
    return pushbackInputStream;
  }
}

