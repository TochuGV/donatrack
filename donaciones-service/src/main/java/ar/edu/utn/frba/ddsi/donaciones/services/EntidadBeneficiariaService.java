package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DonacionRecibidaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResumenResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

public interface EntidadBeneficiariaService {
  Page<EntidadBeneficiariaResponse> findAll(Pageable pageable);
  Page<EntidadBeneficiariaResponse> findAllByRazonSocial(String razonSocial, Pageable pageable);
  List<EntidadBeneficiariaResumenResponse> findAllResumen();
  Slice<DonacionRecibidaResponse> findDonacionesRecibidasById(Long id, Pageable pageable);
  Page<NecesidadResponse> findNecesidadesById(Long id, Pageable pageable);
  EntidadBeneficiariaResponse findById(Long id);
  EntidadBeneficiariaResponse findByUserId(Long id);
  EntidadBeneficiariaResponse create(EntidadBeneficiariaCreateRequest request);
  EntidadBeneficiariaResponse update(Long id, EntidadBeneficiariaUpdateRequest request);
  EntidadBeneficiariaResponse vincularUsuario(Long id, VinculoUsuarioRequest request);
  void delete(Long id);
}
