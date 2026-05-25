package ar.edu.utn.frba.ddsi.donaciones.models.repositories;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.LoteDeDonacion;
import java.util.List;
import java.util.Optional;

public interface LoteRepository {
  //List<LoteDeDonacion> findAll();
  //Optional<LoteDeDonacion> findById(Long idDonacion);
  LoteDeDonacion save(LoteDeDonacion loteDeDonacion);
  //List<LoteDeDonacion> saveAll(List<LoteDeDonacion> lotes);
}
