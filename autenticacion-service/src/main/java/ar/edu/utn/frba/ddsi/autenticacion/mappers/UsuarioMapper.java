package ar.edu.utn.frba.ddsi.autenticacion.mappers;

import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {
  public Usuario toEntity(UsuarioCreateRequest request, String contrasenia) {
    return new Usuario(request.nombre(), contrasenia, request.rol());
  }

  public UsuarioCreateResponse toResponse(Usuario usuario, String contrasenia) {
    return new UsuarioCreateResponse(usuario.getId(), usuario.getNombre(), contrasenia);
  }
}
