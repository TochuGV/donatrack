package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.List;
import org.springframework.stereotype.Repository;

//agregamos repositorio temporal hasta que confirmemos si
// se va a usar el repositorio de entidades o necesidades o los 2
@Repository
public interface NecesidadRepository {
  public List<Necesidad> findAll();

  public Necesidad findById(Long necesidadId);

  public void save(Necesidad necesidadGuardada);

  public void update(Necesidad necesidad);

  public void delete(Long necesidadId, Long entidadId);
}
