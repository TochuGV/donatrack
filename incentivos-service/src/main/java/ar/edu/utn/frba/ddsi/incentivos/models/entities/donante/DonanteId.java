package ar.edu.utn.frba.ddsi.incentivos.models.entities.donante;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class DonanteId implements Serializable {
  private Long id;
  private TipoDonante tipoDonante;
}