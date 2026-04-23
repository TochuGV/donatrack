package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadExtraordinariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRecurrenteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import java.util.List;

public interface EntidadBeneficiariaService {

   List<Necesidad> findAll(EntidadRequest request);

   NecesidadExtraordinariaResponse createExtraordianria(NecesidadExtraordinariaCreateRequest request);
   NecesidadRecurrenteResponse createRecurrente(NecesidadExtraordinariaCreateRequest request);

   // ponemos update porque esta la interfaz TipoNecesidadEstratefia con el metodo estaSatisfecha() para cambiar el estado de la necesidad
   Necesidad update(NecesidadRequest request);
}
