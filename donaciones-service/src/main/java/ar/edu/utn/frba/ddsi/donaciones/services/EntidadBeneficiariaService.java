package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.NecesidadEntidadResponse;

import java.util.List;

import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;
import org.springframework.web.bind.annotation.RequestParam;

public interface EntidadBeneficiariaService {
  List<EntidadBeneficiariaResponse> findAll();
  List<EntidadBeneficiariaResponse> findAllByRazonSocial(String razonSocial);
  EntidadBeneficiariaResponse findById(Long id);
  List<NecesidadEntidadResponse> findNecesidadesById(Long id);
  EntidadBeneficiariaResponse create(EntidadBeneficiariaCreateRequest request);
  EntidadBeneficiariaResponse update(Long id, EntidadBeneficiariaUpdateRequest request);
  EntidadBeneficiariaResponse vincularUsuario(Long id, VinculoUsuarioRequest request);
  void delete(Long id);
}
