package ar.edu.utn.frba.ddsi.frontend.services;


import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.entidadBeneficiaria.*;
import java.util.List;

public interface EntidadBeneficiariaService {
  List<EntidadBeneficiariaResponse> findAll();
  EntidadBeneficiariaResponse findById(Long id);
  List<NecesidadEntidadResponse> findNecesidadesById(Long id);
  EntidadBeneficiariaResponse create(EntidadBeneficiariaCreateRequest request);
  EntidadBeneficiariaResponse update(Long id, EntidadBeneficiariaUpdateRequest request);
  void delete(Long id);
}
