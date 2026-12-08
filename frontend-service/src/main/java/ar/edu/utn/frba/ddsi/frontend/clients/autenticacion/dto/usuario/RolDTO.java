package ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario;

import java.util.Set;

public enum RolDTO {
  DONANTE(Set.of(
    PermisoDTO.CREAR_DONACION,
    PermisoDTO.VER_DONACION,
    PermisoDTO.VER_RANKING,
    PermisoDTO.EDITAR_DONACION,
    PermisoDTO.ELIMINAR_DONACION,
    PermisoDTO.EDITAR_PERFIL,
    PermisoDTO.VER_VIAJES,
    PermisoDTO.VER_INCENTIVOS
  )),
  ENTIDAD_BENEFICIARIA(Set.of(
    PermisoDTO.CREAR_NECESIDAD,
    PermisoDTO.VER_NECESIDAD,
    PermisoDTO.EDITAR_NECESIDAD,
    PermisoDTO.ELIMINAR_NECESIDAD,
    PermisoDTO.VER_DONACION,
    PermisoDTO.VER_ENTREGAS,
    PermisoDTO.VER_VIAJES,
    PermisoDTO.VER_RANKING,
    PermisoDTO.GENERAR_RANKING,
    PermisoDTO.CONFIRMAR_ENTREGA,
    PermisoDTO.EDITAR_PERFIL
  )),
  ADMIN(Set.of(PermisoDTO.values()));

  private final Set<PermisoDTO> permisos;

  RolDTO(Set<PermisoDTO> permisos) {
    this.permisos = permisos;
  }
}
