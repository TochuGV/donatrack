package ar.edu.utn.frba.ddsi.autenticacion.models.entities;

import lombok.Getter;

import java.util.Set;

@Getter
public enum Rol {
  DONANTE(Set.of(Permiso.PERMISO_1)),
  ENTIDAD_BENEFICIARIA(Set.of(Permiso.PERMISO_2)),
  ADMIN(Set.of(Permiso.PERMISO_3));

  private final Set<Permiso> permisos;

  Rol(Set<Permiso> permisos) {
    this.permisos = permisos;
  }
}
