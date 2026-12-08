package ar.edu.utn.frba.ddsi.autenticacion.models.entities;

import lombok.Getter;

import java.util.Set;

@Getter
public enum Rol {
  DONANTE(Set.of(
    Permiso.CREAR_DONACION,
    Permiso.VER_DONACION,
    Permiso.VER_RANKING,
    Permiso.EDITAR_DONACION,
    Permiso.ELIMINAR_DONACION,
    Permiso.EDITAR_PERFIL,
    Permiso.VER_VIAJES,
    Permiso.VER_INCENTIVOS
  )),
  ENTIDAD_BENEFICIARIA(Set.of(
    Permiso.CREAR_NECESIDAD,
    Permiso.VER_NECESIDAD,
    Permiso.EDITAR_NECESIDAD,
    Permiso.ELIMINAR_NECESIDAD,
    Permiso.VER_DONACION,
    Permiso.VER_ENTREGAS,
    Permiso.VER_VIAJES,
    Permiso.VER_RANKING,
    Permiso.GENERAR_RANKING,
    Permiso.CONFIRMAR_ENTREGA,
    Permiso.EDITAR_PERFIL
  )),
  ADMIN(Set.of(Permiso.values()));

  private final Set<Permiso> permisos;

  Rol(Set<Permiso> permisos) {
    this.permisos = permisos;
  }
}
