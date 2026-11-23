package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioDTO;
import ar.edu.utn.frba.ddsi.notificaciones.dto.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoDestinatario;

public interface DestinatarioService {
  DestinatarioDTO getById(TipoDestinatario tipoDestinatario, Long id);
  DestinatarioDTO update(TipoDestinatario tipoDestinatario, Long id, MedioContactoDTO request);
}
