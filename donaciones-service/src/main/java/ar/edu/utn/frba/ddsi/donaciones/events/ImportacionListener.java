package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.events.dto.LoteImportacionEvent;
import ar.edu.utn.frba.ddsi.donaciones.services.ImportacionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ImportacionListener {

  private final ImportacionService importacionService;

  @RabbitListener(queues = "${donatrack.events.queues.importacion-lotes:importacion.lotes.queue}")
  public void procesarLote(LoteImportacionEvent lote) {
    log.info("Lote de importación recibido | importacionId={} lote={} registros={}",
        lote.importacionId(), lote.numeroLote(), lote.filas() != null ? lote.filas().size() : 0);
    try {
      importacionService.procesarLote(lote);
    } catch (Exception e) {
      log.error("Error procesando lote de importación (se descarta para evitar reintentos infinitos) | importacionId={} lote={}",
          lote.importacionId(), lote.numeroLote(), e);
    }
  }
}
