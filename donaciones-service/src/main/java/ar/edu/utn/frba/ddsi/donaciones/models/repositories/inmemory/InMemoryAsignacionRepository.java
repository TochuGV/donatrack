package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.CandidatosAsignacionDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.PuntuacionNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.AsignacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryAsignacionRepository implements AsignacionRepository {
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();
  private final List<CandidatosAsignacionDonacion> rankings = new ArrayList<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  @Override
  public List<CandidatosAsignacionDonacion> findAll(){return new ArrayList<>(rankings);}

  @Override
  public Optional<CandidatosAsignacionDonacion> findByIdDonacion(Long idDonacionBuscada){
    return this.rankings.stream().filter(candidatos -> candidatos.getDonacion().getIdDonacion().equals(idDonacionBuscada)).findFirst();
  }

  @Override
  public Optional<PuntuacionNecesidad> findByPuestoCandidatoDonacion(Long idDonacionBuscada, String algoritmo, Integer puesto) {
    return this.findByIdDonacion(idDonacionBuscada).get().getRankings()
        .stream().filter(ranking -> ranking.origen().equals(algoritmo))
        .findFirst()
        .map(ranking -> ranking.obtenerPorPuesto(puesto));
  }

  @Override
  public List<CandidatosAsignacionDonacion> saveAll(List<CandidatosAsignacionDonacion> rankingsDelDia){
    this.limpiarRepositorio();
    for(CandidatosAsignacionDonacion candidatoAsignacion : rankingsDelDia) {
      candidatoAsignacion.setId(idGenerator.getAndIncrement());
      rankings.add(candidatoAsignacion);
    }
    return rankingsDelDia;
  }

  private void limpiarRepositorio(){
    rankings.clear();
  }

  @Override
  public void deleteByIdDonacion(Long idDonacion){
    this.rankings.removeIf(candidatos -> candidatos.getDonacion().getIdDonacion().equals(idDonacion));

  }
}
