package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.NecesidadEspecificaciones.noVencio;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosNecesidades;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface NecesidadRepository extends
    JpaRepository<Necesidad, Long>,
    JpaSpecificationExecutor<Necesidad>{
  void deleteByEntidadBeneficiaria_Id(Long entidadId);
  //List<Necesidad> findAllByEntidadBeneficiaria_Id(Long entidadId);
  //Se podria optar por esto
  //TODO: ESTO ESTA HACIENDO UN FINDALL A MEMORIA
  //PERO POR COMO ESTA HECHO EL DOMINIO Y EL MODELADO DE DATOS
  //NO SE ME OCURRIO OTRA FORMA
  default List<Necesidad> getNecesidadesActivas(FiltrosNecesidades filtros) {
    // Llamamos al findAll() que nos regala JpaRepository para traerlas de MySQL
    Specification<Necesidad> spec = Specification.where(noVencio());

    List<Necesidad> necesidadesNoVencidas = findAll(spec);
    return necesidadesNoVencidas.stream()
        .filter(n -> {
          if (filtros.getEstaSatisfecha() == null || filtros.getCantidadesRecibidas() == null)
            return true;
          Integer cantidadRecibida = filtros.getCantidadesRecibidas().getOrDefault(n.getId(), 0);
          return n.estaSatisfecha(cantidadRecibida).equals(filtros.getEstaSatisfecha());
        })
        .toList();
  }
}