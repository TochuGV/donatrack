package ar.edu.utn.frba.ddsi.donaciones.models.entities.importador;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

@Component
public class Importador {

  private static final Charset WINDOWS_1252 = Charset.forName("windows-1252");

  public CSVParser importar(InputStream inputStream) {
    try {
      String contenido = decodificarContenido(inputStream);
      Reader reader = new StringReader(contenido);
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

  private String decodificarContenido(InputStream inputStream) throws Exception {
    byte[] bytes = inputStream.readAllBytes();
    int offset = 0;
    if (bytes.length >= 3
        && bytes[0] == (byte) 0xEF
        && bytes[1] == (byte) 0xBB
        && bytes[2] == (byte) 0xBF) {
      // BOM UTF-8 (0xEF, 0xBB, 0xBF) detectado y descartado
      offset = 3;
    }

    try {
      return StandardCharsets.UTF_8.newDecoder()
          .onMalformedInput(CodingErrorAction.REPORT)
          .onUnmappableCharacter(CodingErrorAction.REPORT)
          .decode(ByteBuffer.wrap(bytes, offset, bytes.length - offset))
          .toString();
    } catch (CharacterCodingException e) {
      return new String(bytes, offset, bytes.length - offset, WINDOWS_1252);
    }
  }
}

