package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.callback.CallbackRequest;

public interface CallbackService {
  void loguearCallback(CallbackRequest callback);
}
