package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.NecesidadEntidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RequestParam;

public interface EntidadBeneficiariaService {
  Page<EntidadBeneficiariaResponse> findAll(Pageable pageable);
  Page<EntidadBeneficiariaResponse> findAllByRazonSocial(String razonSocial, Pageable pageable);
  Page<NecesidadResponse> findNecesidadesById(Long id, Pageable pageable);
  EntidadBeneficiariaResponse findById(Long id);
  EntidadBeneficiariaResponse findByUserId(Long id);
  EntidadBeneficiariaResponse create(EntidadBeneficiariaCreateRequest request);
  EntidadBeneficiariaResponse update(Long id, EntidadBeneficiariaUpdateRequest request);
  EntidadBeneficiariaResponse vincularUsuario(Long id, VinculoUsuarioRequest request);
  void delete(Long id);
}
