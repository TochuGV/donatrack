package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.CandidatosAsignacionDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.AsignacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryAsignacionRepository implements AsignacionRepository {
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();
  private final List<CandidatosAsignacionDonacion> rankings = new ArrayList<>();

  @Override
  public List<CandidatosAsignacionDonacion> findAll(){return new ArrayList<>(rankings);}

  @Override
  public Optional<CandidatosAsignacionDonacion> findByIdDonacion(Long idDonacionBuscada){
    return this.rankings.stream().filter(candidatos -> candidatos.getDonacion().getIdDonacion().equals(idDonacionBuscada)).findFirst();
  }

  @Override
  public List<CandidatosAsignacionDonacion> saveAll(List<CandidatosAsignacionDonacion> rankingsDelDia){
    this.limpiarRepositorio();
    rankings.addAll(rankingsDelDia);
    return rankingsDelDia;
  }

  private void limpiarRepositorio(){
    rankings.clear();
  }

}
