package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PersonaJuridicaRepository extends JpaRepository<PersonaJuridica, Long> {
  Optional<PersonaJuridica> findByDocumento_TipoAndDocumento_Valor(TipoDocumento tipoDocumento, String valorDocumento);
  @Query("SELECT p FROM PersonaJuridica p JOIN p.mediosContacto m WHERE m.valor = :valor")
  Optional<PersonaJuridica> findByMedioContacto(@Param("valor") String valor);
  Optional<PersonaJuridica> findByUsuarioId(Long usuarioId);
  List<PersonaJuridica> findByIdNotIn(Collection<Long> ids);
  boolean existsByIdAndUsuarioId(Long id, Long usuarioId);
}