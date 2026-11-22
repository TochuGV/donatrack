package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.events.dto.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import org.springframework.stereotype.Component;

@Component
public class IncentivosEventMapper {
  public MisionCumplidaEvent toEvent(Donante donante, Mision mision) {
    return new MisionCumplidaEvent(
      toEvent(donante),
      mision.getTipo().getNombre()
    );
  }

  public CategoriaCambiadaEvent toEvent(Donante donante, Categoria categoria) {
    return new CategoriaCambiadaEvent(
      toEvent(donante),
      categoria.getNombre()
    );
  }

  private DestinatarioEvent toEvent(Donante donante) {
    String tipoDestinatario = donante.getTipoDonante() == TipoDonante.HUMANA
      ? "DONANTE_HUMANO"
      : "DONANTE_JURIDICO";
    return new DestinatarioEvent(
      donante.getId(),
      tipoDestinatario,
      donante.getNombre(),
      toEvent(donante.getMedioContacto())
    );
  }

  private MedioContactoEvent toEvent(MedioContacto medio) {
    return new MedioContactoEvent(
      medio.getTipo().name(),
      medio.getValor()
    );
  }
}
