package ar.edu.utn.frba.ddsi.donaciones.dto.donantes;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import java.time.LocalDate;
import java.util.List;

public record ImportacionResponse(
  Long id,
  LocalDate fecha,
  Integer exitos,
  Integer fallos,
  List<PersonaHumanaResponse> personasHumanas,
  List<PersonaJuridicaResponse> personasJuricas
) {}
