package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.callback.CallbackRequestDTO;

public interface CallbackService {
  void loguearCallback(CallbackRequestDTO callback);
}
