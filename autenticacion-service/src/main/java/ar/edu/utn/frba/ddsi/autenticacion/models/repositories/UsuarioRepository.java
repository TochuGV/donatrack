package ar.edu.utn.frba.ddsi.autenticacion.models.repositories;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
  Optional<Usuario> findByNombre(String nombre);
  boolean existsByNombre(String nombre);
  boolean existsByNombreAndIdNot(String nombre, Long id);
}
