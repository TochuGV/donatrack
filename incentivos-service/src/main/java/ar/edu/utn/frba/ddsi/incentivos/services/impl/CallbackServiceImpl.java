package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.dto.callback.CallbackRequest;
import ar.edu.utn.frba.ddsi.incentivos.services.CallbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CallbackServiceImpl implements CallbackService {

  @Override
  public void loguearCallback(CallbackRequest callback) {
    log.info("Callback de n8n recibido | fecha={} estado={} detalle={}",
        callback.fecha(), callback.estado(), callback.detalle());
  }
}
