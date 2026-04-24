package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRequestUpdate;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.NecesidadExtraordinariaEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.NecesidadRecurrenteEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.TipoNecesidadEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepositorio;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final EntidadBeneficiariaRepositorio entidadBeneficiariaRepositorio;
  // Las necesidades dependen de la entidadBeneficia entonces por cascada se guardan en EntidadBeneficiariaRepositorio

  public EntidadBeneficiariaServiceImpl(EntidadBeneficiariaRepositorio entidadBeneficiariaRepositorio) {
    this.entidadBeneficiariaRepositorio = entidadBeneficiariaRepositorio;
  }

  @Override
  public List<Necesidad> findAll(EntidadRequest request) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findById(request.entidadId());
    return entidad.getNecesidades();
  }

  @Override
  public NecesidadResponse update(NecesidadRequestUpdate request) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findById(request.entidadId());
    Necesidad necesidad = entidad.findNecesidadById(request.necesidadId());
    //TODO: En este lugar deberia estar el codigo de cambio de estado de la necesidad
    return toResponse(entidad, necesidad);
  }

  @Override
  public NecesidadResponse createNecesidad(NecesidadRequest request) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findById(request.entidadId());
    TipoNecesidadEstrategia tipoNecesidad = crearSegunTipo(request.periodo());
    //El 0L es para hardcodear por ahora la asignacion de ID a la nacesidad por bienes de implementacion de la primera entrega (es temporal)
    Necesidad nuevaNecesidad = new Necesidad(0L, request.subCategoria(), request.descripcion(), tipoNecesidad, request.bienes());
    return toResponse(entidad, nuevaNecesidad);
  }

  // RESPONSES Y FUNCIONES AUXILIARES

  // Esto soluciona tener que crear 2 metodos distintos repitiendo logica, uno para crear una necesidad extraordinaria y para necesidad recurrente
  private TipoNecesidadEstrategia crearSegunTipo(Periodo periodo) {
    return periodo == null ? new NecesidadExtraordinariaEstrategia() : new NecesidadRecurrenteEstrategia(periodo);
  }

  // por cuestiones de legibilidad decidimos hacer este metodo
  private NecesidadResponse toResponse(EntidadBeneficiaria entidad, Necesidad nuevaNecesidad) {
    return new NecesidadResponse(
        nuevaNecesidad.getBienes(),
        nuevaNecesidad.getSubCategoria(),
        nuevaNecesidad.getDescripcion(),
        nuevaNecesidad.getTipo().getPeriodo()
    );
  }
}

/*
  @Override
  public NecesidadExtraordinariaResponse createExtraordianria(NecesidadExtraordinariaCreateRequest request) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findById(request.entidadId());
    TipoNecesidadEstrategia tipoNecesidad = new NecesidadExtraordinariaEstrategia();
    //El 0L es para hardcodear por ahora la asignacion de ID a la nacesidad por bienes de implementacion de la primera entrega (es temporal)
    Necesidad nuevaNecesidad = new Necesidad(0L, request.subCategoria(), request.descripcion(), tipoNecesidad, request.bienes());
    return respuestaExtraordinaria(entidad, nuevaNecesidad, request.tipoDeEvento());
  }

  @Override
  public NecesidadRecurrenteResponse createRecurrente(NecesidadRecurrenteCreateRequest request) {
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findById(request.entidadId());
    TipoNecesidadEstrategia tipoNecesidad = new NecesidadRecurrenteEstrategia(request.periodo());
    Necesidad nuevaNecesidad = new Necesidad(0L, request.subCategoria(), request.descripcion(), tipoNecesidad, request.bienes());
    return null;
  }

  public NecesidadExtraordinariaResponse respuestaExtraordinaria(EntidadBeneficiaria entidad, Necesidad necesidad, TipoDeEvento evento) {
    return new NecesidadExtraordinariaResponse(
        necesidad.getNecesidadId(),
        entidad.getEntidadId(),
        necesidad.getSubCategoria(),
        evento
    );
  }
*/
