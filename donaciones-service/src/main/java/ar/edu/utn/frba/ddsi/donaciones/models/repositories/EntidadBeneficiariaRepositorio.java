package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface EntidadBeneficiariaRepositorio {
  public EntidadBeneficiaria findEntidadById(Long id);

  public List<EntidadBeneficiaria> findAll();

  public void save(EntidadBeneficiaria entidad);

  public void update(EntidadBeneficiaria entidad);

  public void delete(EntidadBeneficiaria entidad);
}


