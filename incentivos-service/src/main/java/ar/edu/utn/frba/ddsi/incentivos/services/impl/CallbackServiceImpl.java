package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.dto.callback.CallbackRequest;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.incentivos.services.CallbackService;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class CallbackServiceImpl implements CallbackService {

  private static final Logger log = LoggerFactory.getLogger(CallbackServiceImpl.class);

  @Override
  public void loguearCallback(CallbackRequest callback) {
    log.info("[n8n] - Callback recibido - Fecha: {} | Estado: {} | Detalle: {}",
        callback.fecha(), callback.estado(), callback.detalle());
  }

}
