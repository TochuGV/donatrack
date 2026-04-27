package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface EntidadBeneficiariaRepositorio {

  public EntidadBeneficiaria findEntidadById(Long id);

  public List<Bien> bien();

  public void updateNecesidad(long id);

  public List<Necesidad> findAll();

  public void deleteNecesidad(Long iD);
}

