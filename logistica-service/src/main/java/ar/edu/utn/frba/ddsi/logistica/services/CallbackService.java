package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RegistroGrupoResponse;

public interface CallbackService {
  RegistroGrupoResponse registrarNombreGrupo();
  void actualizarWebhookAlArrancar();
}