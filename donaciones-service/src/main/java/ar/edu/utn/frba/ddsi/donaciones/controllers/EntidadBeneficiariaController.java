package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.common.dto.pageable.SliceResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DonacionRecibidaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResumenResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/entidades-beneficiarias")
public class EntidadBeneficiariaController {
  private final EntidadBeneficiariaService entidadBeneficiariaService;

  @GetMapping
  public PageResponse<EntidadBeneficiariaResponse> getAll(
    @RequestParam(required = false) String razonSocial,
    @PageableDefault(size = 9) Pageable pageable) {
    return PageResponse.from(this.entidadBeneficiariaService.findAll(pageable));
  }

  @GetMapping(params = "razonSocial")
  public PageResponse<EntidadBeneficiariaResponse> getAllByRazonSocial(
    @RequestParam String razonSocial,
    @PageableDefault(size = 9, sort = "razonSocial") Pageable pageable) {
    return PageResponse.from(this.entidadBeneficiariaService.findAllByRazonSocial(razonSocial, pageable));
  }

  @GetMapping("/resumen")
  public List<EntidadBeneficiariaResumenResponse> getAllResumen() {
    return this.entidadBeneficiariaService.findAllResumen();
  }

  @GetMapping("/{id}/donaciones-recibidas")
  public SliceResponse<DonacionRecibidaResponse> getDonacionesRecibidas(
    @PathVariable Long id,
    @PageableDefault(size = 5) Pageable pageable) {
    return SliceResponse.from(this.entidadBeneficiariaService.findDonacionesRecibidasById(id, pageable));
  }

  @GetMapping("/{id}")
  public EntidadBeneficiariaResponse getById(@PathVariable Long id) {
    return this.entidadBeneficiariaService.findById(id);
  }

  @GetMapping("/users/{id}")
  @PreAuthorize("hasRole('ADMIN') or #id == @authorizationUtil.usuarioActual()")
  public EntidadBeneficiariaResponse getByUserId(@PathVariable Long id) {
    return this.entidadBeneficiariaService.findByUserId(id);
  }

  @GetMapping("/{id}/necesidades")
  public PageResponse<NecesidadResponse> getNecesidades(
    @PathVariable Long id,
    @PageableDefault(size = 9) Pageable pageable) {
    return PageResponse.from(this.entidadBeneficiariaService.findNecesidadesById(id, pageable));
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_ENTIDADES')")
  @ResponseStatus(HttpStatus.CREATED)
  public EntidadBeneficiariaResponse create(@Valid @RequestBody EntidadBeneficiariaCreateRequest request) {
    return this.entidadBeneficiariaService.create(request);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('EDITAR_PERFIL', 'GESTIONAR_ENTIDADES')")
  public EntidadBeneficiariaResponse update(@PathVariable Long id, @Valid @RequestBody EntidadBeneficiariaUpdateRequest request) {
    return this.entidadBeneficiariaService.update(id, request);
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') and hasAuthority('GESTIONAR_ENTIDADES')")
  public EntidadBeneficiariaResponse updateUserId(@PathVariable Long id, @Valid @RequestBody VinculoUsuarioRequest request) {
    return this.entidadBeneficiariaService.vincularUsuario(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') and hasAuthority('GESTIONAR_ENTIDADES')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.entidadBeneficiariaService.delete(id);
  }
}
