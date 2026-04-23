package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidad.EntidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadExtraordinariaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRecurrenteResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.NecesidadExtraordinariaEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.TipoNecesidadEstrategia;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepositorio;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService{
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
    public NecesidadExtraordinariaResponse createExtraordianria(NecesidadExtraordinariaCreateRequest request) {
        EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findById(request.entidadId());
        TipoNecesidadEstrategia tipoNecesidad = new NecesidadExtraordinariaEstrategia();
        //TODO
        //Necesidad nuevaNecesidad = new Necesidad(request.subCategoria(),request.descripcion(), tipoNecesidad,  );
        return null;
    }

    public NecesidadRecurrenteResponse createRecurrente(NecesidadExtraordinariaCreateRequest request){
        return null;
    }


    @Override
    public Necesidad update(NecesidadRequest request) {
        //TODO
        return null;
    }
}
