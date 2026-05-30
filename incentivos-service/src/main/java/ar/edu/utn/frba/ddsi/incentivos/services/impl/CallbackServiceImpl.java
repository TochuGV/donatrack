package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.dto.callback.CallbackRequestDTO;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.incentivos.services.CallbackService;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class CallbackServiceImpl implements CallbackService {

  private static final Logger log = LoggerFactory.getLogger(CallbackServiceImpl.class);

  @Override
  public void loguearCallback(CallbackRequestDTO callback) {
    this.validateCallbackRequest(callback);
    log.info("[n8n] - Callback recibido - Fecha: {} | Estado: {} | Detalle: {}",
        callback.fecha(), callback.estado(), callback.detalle());
  }

  private void validateCallbackRequest(CallbackRequestDTO callback) {
    if (callback == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (callback.estado() == null || callback.estado().isBlank()) throw new BusinessException("El estado es obligatorio.");
    if (callback.detalle() == null || callback.detalle().isBlank()) throw new BusinessException("Falta el detalle.");
    if (callback.fecha() == null || callback.fecha().isBlank()) throw new BusinessException("Falta la fecha.");
  }
}
