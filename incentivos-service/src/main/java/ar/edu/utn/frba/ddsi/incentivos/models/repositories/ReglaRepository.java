package ar.edu.utn.frba.ddsi.incentivos.models.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.regla.Regla;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReglaRepository extends JpaRepository<Regla, Long> {
}
