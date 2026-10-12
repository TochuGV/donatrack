package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PersonaHumanaRepository extends JpaRepository<PersonaHumana, Long> {
  Optional<PersonaHumana> findByDocumento_TipoAndDocumento_Valor(TipoDocumento tipoDocumento, String valorDocumento);
  @Query("SELECT p FROM PersonaHumana p JOIN p.mediosContacto m WHERE m.valor = :valor")
  Optional<PersonaHumana> findByMedioContacto(@Param("valor") String valor);
  Optional<PersonaHumana> findByUsuarioId(Long usuarioId);
  List<PersonaHumana> findByIdNotIn(Collection<Long> ids);
  boolean existsByIdAndUsuarioId(Long id, Long usuarioId);

  @Query("""
        SELECT p FROM PersonaHumana p
        WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :q, '%'))
           OR LOWER(p.apellido) LIKE LOWER(CONCAT('%', :q, '%'))
           OR p.documento.valor LIKE CONCAT('%', :q, '%')
        LIMIT 10
    """)
  List<PersonaHumana> buscarTop10(@Param("q") String q);

  List<PersonaHumana> findTop10ByOrderByIdAsc();
}