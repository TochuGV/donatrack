package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.*;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.MedioContacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Direccion;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class LogisticaEventMapper {
  public InicioDeRutaDonanteEvent toInicioDeRutaDonanteEvent(Contacto donante, List<Donacion> donaciones, String enlace) {
    return new InicioDeRutaDonanteEvent(
      toEvent(donante),
      toEvent(donaciones),
      enlace
    );
  }

  public InicioDeRutaEntidadBeneficiariaEvent toInicioDeRutaEntidadBeneficiariaEvent(Contacto entidadBeneficiaria, List<Donacion> donaciones, String enlace) {
    return new InicioDeRutaEntidadBeneficiariaEvent(
      toEvent(entidadBeneficiaria),
      toEvent(donaciones),
      enlace
    );
  }

  public EntregaExitosaDonanteEvent toEntregaExitosaDonanteEvent(Entrega entrega, Ruta ruta, Contacto donante, List<Donacion> donaciones) {
    return new EntregaExitosaDonanteEvent(
      toEvent(entrega),
      toEvent(donante),
      toEvent(donaciones),
      toEvent(entrega, ruta.getCamionAsociado()),
      donaciones.getFirst().getEntidadBeneficiaria().getAlias()
    );
  }

  public EntregaExitosaEntidadBeneficiariaEvent toEntregaExitosaEntidadBeneficiariaEvent(Entrega entrega, Ruta ruta, Contacto entidadBeneficiaria, List<Donacion> donaciones) {
    return new EntregaExitosaEntidadBeneficiariaEvent(
      toEvent(entrega),
      toEvent(entidadBeneficiaria),
      toEvent(donaciones),
      toEvent(entrega, ruta.getCamionAsociado()),
      donaciones.getFirst().getDonante().getAlias()
    );
  }

  public EntregaNoSatisfactoriaDonanteEvent toEntregaNoSatisfactoriaDonanteEvent(Entrega entrega, Contacto donante, List<Donacion> donaciones, String motivo) {
    return new EntregaNoSatisfactoriaDonanteEvent(
      toEvent(entrega),
      toEvent(donante),
      toEvent(donaciones),
      motivo
    );
  }

  public EntregaNoSatisfactoriaEntidadBeneficiariaEvent toEntregaNoSatisfactoriaEntidadBeneficiariaEvent(Entrega entrega, Contacto entidadBeneficiaria, List<Donacion> donaciones, String motivo) {
    return new EntregaNoSatisfactoriaEntidadBeneficiariaEvent(
      toEvent(entrega),
      toEvent(entidadBeneficiaria),
      toEvent(donaciones),
      motivo
    );
  }

  public EntregaNoSatisfactoriaAdminEvent toEntregaNoSatisfactoriaAdminEvent(Entrega entrega, String motivo) {
    return new EntregaNoSatisfactoriaAdminEvent(
      toEvent(entrega),
      motivo
    );
  }

  private DestinatarioEvent toEvent(Contacto contacto) {
    return new DestinatarioEvent(
      contacto.getContactoId(),
      contacto.getTipoContacto().name(),
      contacto.getAlias(),
      toEvent(contacto.getMedioContacto())
    );
  }

  private DonacionEvent toEvent(Donacion donacion) {
    return new DonacionEvent(
      donacion.getId()
    );
  }

  private List<DonacionEvent> toEvent(List<Donacion> donaciones) {
    return donaciones.stream()
      .map(this::toEvent)
      .toList();
  }

  private ComprobanteEntregaEvent toEvent(Entrega entrega, Camion camion) {
    LocalDateTime fechaInicioEstadoFinal = entrega.estadoActual().getFechaInicio();

    return new ComprobanteEntregaEvent(
      fechaInicioEstadoFinal.toLocalDate().toString(),
      fechaInicioEstadoFinal.toLocalTime().toString(),
      toEvent(camion)
    );
  }

  private CamionEvent toEvent(Camion camion) {
    return new CamionEvent(
      camion.getId().toHexString(),
      camion.getPatente()
    );
  }

  private EntregaEvent toEvent(Entrega entrega) {
    return new EntregaEvent(
      entrega.getId().toHexString(),
      toEvent(entrega.getDestino())
    );
  }

  private DireccionEvent toEvent(Direccion direccion) {
    return new DireccionEvent(
      direccion.getCalle()
    );
  }

  private MedioContactoEvent toEvent(MedioContacto medio) {
    return new MedioContactoEvent(
      medio.getTipo().name(),
      medio.getValor()
    );
  }
}
