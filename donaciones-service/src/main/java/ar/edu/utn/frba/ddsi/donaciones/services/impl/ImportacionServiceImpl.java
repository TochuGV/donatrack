package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.constants.ColumnasCSV;
import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ImportacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaImportadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaImportadaRequest;
import ar.edu.utn.frba.ddsi.donaciones.events.ImportacionPublisher;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.FilaImportacionEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.LoteImportacionEvent;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.ImportacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.EstadoImportacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.Importacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.Importador;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.ImportacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.ImportacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaJuridicaService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
@Slf4j
public class ImportacionServiceImpl implements ImportacionService {

  @Value("${importaciones.tamanio-lote:400}")
  private int tamanioLote;

  private final ImportacionRepository repository;
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final Importador importador;
  private final ImportacionMapper mapper;
  private final ImportacionPublisher importacionPublisher;
  private final MeterRegistry meterRegistry;
  private final Map<Long, Map<String, AtomicInteger>> erroresPorImportacion = new ConcurrentHashMap<>();

  @Override
  public ImportacionResponse importar(MultipartFile archivo) {
    if (archivo == null || archivo.isEmpty()) {
      throw new IllegalArgumentException("El archivo CSV no puede estar vacío.");
    }

    Importacion importacion = new Importacion();
    importacion.setEstado(EstadoImportacion.EN_PROCESO);
    importacion.setPorcentaje(0);
    importacion = this.repository.save(importacion);

    try (InputStream is = archivo.getInputStream();
         CSVParser records = importador.importar(is)) {

      Map<String, String> columnas = mapearCabecerasNormalizadas(records.getHeaderNames());
      String colTipoPersona = resolverColumnaRequerida(columnas, ColumnasCSV.TIPO_PERSONA);
      String colTipoDoc = resolverColumnaRequerida(columnas, ColumnasCSV.TIPO_DOC);
      String colDocumento = resolverColumnaRequerida(columnas, ColumnasCSV.DOCUMENTO);
      String colNombreRazonSocial = resolverColumnaRequerida(columnas, ColumnasCSV.NOMBRE_RAZON_SOCIAL);
      String colEmail = resolverColumnaOpcional(columnas, ColumnasCSV.EMAIL);
      String colTelefono = resolverColumnaOpcional(columnas, ColumnasCSV.TELEFONO);

      List<List<FilaImportacionEvent>> todosLosLotes = new ArrayList<>();
      List<FilaImportacionEvent> batch = new ArrayList<>(this.tamanioLote);
      int totalRegistros = 0;

      for (CSVRecord record : records) {
        totalRegistros++;
        FilaImportacionEvent fila = new FilaImportacionEvent(
            obtenerValor(record, colTipoPersona).toUpperCase(),
            obtenerValor(record, colTipoDoc).toUpperCase(),
            obtenerValor(record, colDocumento),
            obtenerValor(record, colNombreRazonSocial),
            obtenerValorOpcional(record, colEmail),
            obtenerValorOpcional(record, colTelefono)
        );
        batch.add(fila);

        if (batch.size() >= this.tamanioLote) {
          todosLosLotes.add(new ArrayList<>(batch));
          batch.clear();
        }
      }

      if (!batch.isEmpty() || todosLosLotes.isEmpty()) {
        todosLosLotes.add(new ArrayList<>(batch));
      }

      importacion.setTotalRegistros(totalRegistros);
      importacion.setPorcentaje(0);
      importacion = this.repository.save(importacion);

      int numeroLote = 1;
      int cantidadLotes = todosLosLotes.size();
      for (int i = 0; i < cantidadLotes; i++) {
        boolean esUltimo = (i == cantidadLotes - 1);
        this.importacionPublisher.publicarLote(
            new LoteImportacionEvent(
                importacion.getId(),
                numeroLote++,
                esUltimo,
                totalRegistros,
                todosLosLotes.get(i)
            )
        );
      }

      this.meterRegistry.counter("donatrack.importaciones.csv", "resultado", "encolada").increment();
      log.info("Importación CSV encolada | importacionId={} registros={} lotes={}",
          importacion.getId(), totalRegistros, cantidadLotes);

    } catch (Exception e) {
      log.error("Error procesando y encolando archivo CSV | importacionId={}", importacion.getId(), e);
      importacion.marcarError();
      this.repository.save(importacion);
      this.meterRegistry.counter("donatrack.importaciones.csv", "resultado", "error").increment();
      throw new RuntimeException("Error al procesar el archivo CSV: " + e.getMessage(), e);
    }

    return this.mapper.toResponse(importacion);
  }

  @Override
  public void procesarLote(LoteImportacionEvent lote) {
    Importacion importacion = this.repository.findById(lote.importacionId())
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró la importación con ID: " + lote.importacionId()));

    if (lote.totalRegistros() != null && lote.totalRegistros() > 0) {
      importacion.setTotalRegistros(lote.totalRegistros());
    }

    int exitos = 0;
    int fallos = 0;
    Map<String, AtomicInteger> erroresAcumulados =
        this.erroresPorImportacion.computeIfAbsent(importacion.getId(), id -> new ConcurrentHashMap<>());

    if (lote.filas() != null) {
      for (FilaImportacionEvent fila : lote.filas()) {
        try {
          this.procesarFila(fila, importacion.getId());
          exitos++;
        } catch (Exception e) {
          String categoriaError = clasificarErrorImportacion(e);
          erroresAcumulados.computeIfAbsent(categoriaError, k -> new AtomicInteger()).incrementAndGet();
          fallos++;
        }
      }
    }

    importacion.incrementarExitos(exitos);
    importacion.incrementarFallos(fallos);
    importacion.calcularPorcentaje();

    if (lote.esUltimoLote()) {
      importacion.finalizar();
      Map<String, AtomicInteger> erroresFinales = this.erroresPorImportacion.remove(importacion.getId());
      if (importacion.getFallos() > 0 && erroresFinales != null && !erroresFinales.isEmpty()) {
        String resumenErrores = erroresFinales.entrySet().stream()
            .sorted(Map.Entry.<String, AtomicInteger>comparingByValue(Comparator.comparingInt(AtomicInteger::get)).reversed())
            .map(entry -> entry.getKey() + "(" + entry.getValue().get() + ")")
            .collect(Collectors.joining(","));
        log.warn("Importación CSV finalizada con errores | importacionId={} exitos={} fallos={} porcentaje={} errores={}",
            importacion.getId(), importacion.getExitos(), importacion.getFallos(), importacion.getPorcentaje(), resumenErrores);
      } else {
        log.info("Importación CSV finalizada | importacionId={} exitos={} fallos={} porcentaje={}",
            importacion.getId(), importacion.getExitos(), importacion.getFallos(), importacion.getPorcentaje());
      }
    }

    this.repository.save(importacion);
  }

  private String clasificarErrorImportacion(Exception e) {
    String msg = e.getMessage();
    if (msg == null || msg.isBlank()) {
      return e.getClass().getSimpleName();
    }
    String lower = msg.toLowerCase();
    if (lower.contains("correo electrónico") && lower.contains("formato válido")) {
      return "formato_invalido_email";
    }
    if (lower.contains("teléfono") || lower.contains("whatsapp")) {
      return "formato_invalido_telefono";
    }
    if (lower.contains("ya se encuentra registrado")) {
      return "medio_contacto_duplicado";
    }
    if (lower.contains("correo válido") || lower.contains("al menos un correo")) {
      return "email_faltante";
    }
    if (lower.contains("dni debe contener")) {
      return "dni_invalido";
    }
    if (lower.contains("cuit/cuil")) {
      return "cuit_cuil_invalido";
    }
    if (lower.contains("documento es obligatorio")) {
      return "documento_faltante";
    }
    if (lower.contains("nombre es obligatorio")) {
      return "nombre_faltante";
    }
    if (lower.contains("apellido es obligatorio")) {
      return "apellido_faltante";
    }
    if (lower.contains("razón social es obligatoria")) {
      return "razon_social_faltante";
    }
    if (lower.contains("tipo de persona no soportado")) {
      return "tipo_persona_invalido";
    }
    if (lower.contains("medio de contacto")) {
      return "medio_contacto_invalido";
    }
    if (lower.contains("duplicate entry") || lower.contains("constraint")) {
      return "registro_duplicado_bd";
    }
    return e.getClass().getSimpleName();
  }

  @Override
  @Transactional(readOnly = true)
  public List<ImportacionResponse> findAll() {
    return this.repository.findAllByOrderByIdDesc().stream()
        .map(this.mapper::toResponse)
        .toList();
  }

  private void procesarFila(FilaImportacionEvent fila, Long importacionId) {
    DocumentoDTO documento = new DocumentoDTO(fila.tipoDoc(), fila.documento());

    if ("HUMANA".equalsIgnoreCase(fila.tipoPersona())) {
      this.procesarHumana(fila, documento, importacionId);
    } else if ("JURIDICA".equalsIgnoreCase(fila.tipoPersona())) {
      this.procesarJuridica(fila, documento, importacionId);
    } else {
      throw new IllegalArgumentException("Tipo de persona no soportado: " + fila.tipoPersona());
    }
  }

  private void procesarHumana(FilaImportacionEvent fila, DocumentoDTO documento, Long importacionId) {
    List<MedioContactoHumanoDTO> contactosHumanos = new ArrayList<>();
    String email = fila.email() != null ? fila.email().trim() : "";
    String telefono = fila.telefono() != null ? fila.telefono().trim() : "";

    if (!email.isBlank()) {
      contactosHumanos.add(new MedioContactoHumanoDTO("CORREO", email, true));
    }
    if (!telefono.isBlank()) {
      contactosHumanos.add(new MedioContactoHumanoDTO("WHATSAPP", telefono, false));
      contactosHumanos.add(new MedioContactoHumanoDTO("SMS", telefono, false));
    }

    String[] nombreCompleto = this.separarNombreYApellido(fila.nombreRazonSocial());
    String nombre = nombreCompleto[0];
    String apellido = nombreCompleto[1];

    PersonaHumanaImportadaRequest humanaDTO = new PersonaHumanaImportadaRequest(
        nombre,
        apellido,
        documento,
        contactosHumanos
    );
    this.personaHumanaService.procesarDonanteImportado(humanaDTO, importacionId);
  }

  private void procesarJuridica(FilaImportacionEvent fila, DocumentoDTO documento, Long importacionId) {
    String razonSocial = fila.nombreRazonSocial() != null ? fila.nombreRazonSocial().trim() : "";

    List<MedioContactoDTO> contactosJuridicos = new ArrayList<>();
    String email = fila.email() != null ? fila.email().trim() : "";
    String telefono = fila.telefono() != null ? fila.telefono().trim() : "";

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
    this.personaJuridicaService.procesarDonanteImportado(juridicaDTO, importacionId);
  }

  private String[] separarNombreYApellido(String nombreCompleto) {
    String[] partes = nombreCompleto.trim().split("\\s+", 2);
    return new String[]{partes[0], partes.length > 1 ? partes[1] : null};
  }

  private Map<String, String> mapearCabecerasNormalizadas(List<String> headers) {
    Map<String, String> mapa = new HashMap<>();
    if (headers != null) {
      for (String header : headers) {
        if (header != null) {
          mapa.putIfAbsent(normalizarNombreColumna(header), header);
        }
      }
    }
    return mapa;
  }

  private String resolverColumnaRequerida(Map<String, String> columnas, String nombreEsperado) {
    String real = columnas.get(normalizarNombreColumna(nombreEsperado));
    if (real == null) {
      throw new IllegalArgumentException("No se encontró la columna requerida '" + nombreEsperado + "' en el archivo CSV.");
    }
    return real;
  }

  private String resolverColumnaOpcional(Map<String, String> columnas, String nombreEsperado) {
    return columnas.get(normalizarNombreColumna(nombreEsperado));
  }

  private String normalizarNombreColumna(String nombre) {
    String limpio = nombre.replace("\uFEFF", "").trim();
    String sinTildes = Normalizer.normalize(limpio, Normalizer.Form.NFD)
        .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    return sinTildes.toLowerCase(Locale.ROOT);
  }

  private String obtenerValor(CSVRecord record, String columna) {
    String valor = record.isSet(columna) ? record.get(columna) : null;
    return valor != null ? valor.trim() : "";
  }

  private String obtenerValorOpcional(CSVRecord record, String columna) {
    if (columna == null || !record.isMapped(columna) || !record.isSet(columna)) {
      return null;
    }
    String valor = record.get(columna);
    return valor != null ? valor.trim() : null;
  }
}
