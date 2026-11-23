package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioDTO;
import ar.edu.utn.frba.ddsi.notificaciones.dto.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.notificaciones.mappers.NotificacionMapper;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.DestinatarioId;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.DestinatarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DestinatarioServiceImpl implements DestinatarioService {
  private final DestinatarioRepository repository;
  private final NotificacionMapper mapper;

  @Override
  public DestinatarioDTO getById(TipoDestinatario tipoDestinatario, Long id) {
    return this.mapper.toDTO(this.buscarPorId(tipoDestinatario, id));
  }

  @Override
  public DestinatarioDTO update(TipoDestinatario tipoDestinatario, Long id, MedioContactoDTO request) {
    if (request.valor() == null || request.valor().isBlank()) {
      throw new IllegalArgumentException("El valor del medio de contacto es obligatorio.");
    }

    TipoMedioContacto tipo = request.tipoMedioContacto() != null
      ? TipoMedioContacto.valueOf(request.tipoMedioContacto())
      : TipoMedioContacto.CORREO;

    Destinatario destinatario = this.buscarPorId(tipoDestinatario, id);
    destinatario.setMedioContacto(new MedioContacto(tipo, request.valor().trim()));

    return this.mapper.toDTO(this.repository.save(destinatario));
  }

  private Destinatario buscarPorId(TipoDestinatario tipoDestinatario, Long id) {
    DestinatarioId destinatarioId = new DestinatarioId(tipoDestinatario, id);
    return this.repository.findById(destinatarioId)
      .orElseThrow(() -> new ResourceNotFoundException(
        "No se encontró ningún destinatario de tipo " + tipoDestinatario + " con el ID: " + id
      ));
  }
}
