package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.importador.Importacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImportacionRepository extends JpaRepository<Importacion, Long> {
  List<Importacion> findAllByOrderByIdDesc();
}
