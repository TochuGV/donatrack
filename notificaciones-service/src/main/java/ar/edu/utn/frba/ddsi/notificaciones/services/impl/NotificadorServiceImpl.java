package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.events.NotificacionesEventMapper;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.DestinatarioEvent;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.DestinatarioId;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificadorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;

import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

@Slf4j
@Service
public class NotificadorServiceImpl implements NotificadorService {
  private final Notificador notificador;
  private final NotificacionRepository repository;
  private final DestinatarioRepository destinatarioRepository;
  private final NotificacionesEventMapper mapper;
  private final TransactionTemplate transaccionAislada;

  public NotificadorServiceImpl(Notificador notificador, NotificacionRepository repository, DestinatarioRepository destinatarioRepository, NotificacionesEventMapper mapper, PlatformTransactionManager transactionManager) {
    this.notificador = notificador;
    this.repository = repository;
    this.destinatarioRepository = destinatarioRepository;
    this.mapper = mapper;
    this.transaccionAislada = new TransactionTemplate(transactionManager);
    this.transaccionAislada.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
  }

  @Override
  public void notificar(DestinatarioEvent destinatarioEvent, String mensaje){
    Destinatario destinatario = buscarOCrearDestinatario(destinatarioEvent);
    Notificacion notificacion = notificador.enviarNotificacion(destinatario, mensaje);
    this.repository.save(notificacion);
  }

  @Override
  public void notificarAdministradores(String mensaje) {
    List<Destinatario> administradores = destinatarioRepository.findByIdTipoDestinatario(TipoDestinatario.ADMINISTRADOR);
    if (administradores.isEmpty()) {
      log.warn("No hay destinatarios administradores registrados para recibir la notificación | mensaje={}", mensaje);
      return;
    }

    for (Destinatario administrador : administradores) {
      Notificacion notificacion = notificador.enviarNotificacion(administrador, mensaje);
      this.repository.save(notificacion);
    }
  }

  private Destinatario buscarOCrearDestinatario(DestinatarioEvent destinatarioEvent) {
    TipoDestinatario tipo = TipoDestinatario.valueOf(destinatarioEvent.tipoDestinatario());
    Long id = destinatarioEvent.id();
    DestinatarioId destinatarioId = new DestinatarioId(tipo, id);

    return destinatarioRepository.findById(destinatarioId)
            .map(existente -> actualizarSiCambio(existente, destinatarioEvent))
            .orElseGet(() -> {
                try {
                  Destinatario nuevoDestinatario = mapper.toEntity(destinatarioEvent);
                  return transaccionAislada.execute(status ->
                          destinatarioRepository.saveAndFlush(nuevoDestinatario));
                } catch (DataIntegrityViolationException e) {
                  // Si falla por Duplicate Entry, otro hilo de RabbitMQ
                  // nos "ganó" y ya lo insertó, lo volvemos a buscar.
                  return destinatarioRepository.findById(destinatarioId)
                          .orElseThrow(() -> new RuntimeException("Fallo de concurrencia en Destinatario: " + destinatarioId));
                }
            });
  }

  private Destinatario actualizarSiCambio(Destinatario existente, DestinatarioEvent evento) {
    boolean cambio = false;

    if (evento.alias() != null && !evento.alias().isBlank() && !evento.alias().equals(existente.getAlias())) {
      existente.setAlias(evento.alias());
      cambio = true;
    }

    if (evento.medioContacto() != null && evento.medioContacto().tipo() != null && evento.medioContacto().valor() != null) {
      TipoMedioContacto nuevoTipo = TipoMedioContacto.valueOf(evento.medioContacto().tipo());
      String nuevoValor = evento.medioContacto().valor();
      MedioContacto actual = existente.getMedioContacto();
      if (actual == null || actual.getTipo() != nuevoTipo || !nuevoValor.equals(actual.getValor())) {
        existente.setMedioContacto(new MedioContacto(nuevoTipo, nuevoValor));
        cambio = true;
      }
    }

    return cambio ? destinatarioRepository.save(existente) : existente;
  }
}
