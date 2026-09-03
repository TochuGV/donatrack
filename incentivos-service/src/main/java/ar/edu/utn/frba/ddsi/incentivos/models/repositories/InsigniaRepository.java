package ar.edu.utn.frba.ddsi.incentivos.models.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Insignia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InsigniaRepository extends JpaRepository<Insignia, Long> {
}
