package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.FotoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.CategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.SubcategoriaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Ubicacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class EntidadBeneficiariaMapper {
  public EntidadBeneficiaria toEntity(EntidadBeneficiariaCreateRequest request, UbicacionDTO ubicacionDTO) {
    if (request.representantes() == null) {
      throw new IllegalArgumentException("Necesita agregar si o si un representante");
    }

    List<Representante> representantes = request.representantes().stream()
      .map(this::toEntity)
      .collect(Collectors.toCollection(ArrayList::new));

    return new EntidadBeneficiaria(
      request.razonSocial(),
      request.descripcion(),
      toEntity(request.direccion(), ubicacionDTO),
      request.telefono(),
      request.foto() != null ? new Foto(request.foto().url(), request.foto().descripcion()) : null,
      representantes);
  }

  public EntidadBeneficiariaResponse toResponse(EntidadBeneficiaria entidad) {
    return new EntidadBeneficiariaResponse(
        entidad.getId(),
        entidad.getRazonSocial(),
        entidad.getDescripcion(),
        this.toResponse(entidad.getDireccion().getUbicacion()),
        this.toResponse(entidad.getDireccion()),
        entidad.getTelefono(),
        this.toDTO(entidad.getFoto()),
        this.toResponse(entidad.obtenerRepresentantes())
    );
  }

  public EntidadBeneficiariaResumenResponse toResumenResponse(EntidadBeneficiaria entidad) {
    Direccion dir = entidad.getDireccion();
    Ubicacion ubi = dir != null ? dir.getUbicacion() : null;
    return new EntidadBeneficiariaResumenResponse(
        entidad.getId(),
        entidad.getRazonSocial(),
        dir != null ? this.toResponse(dir) : null,
        ubi != null ? this.toResponse(ubi) : null
    );
  }

  public Representante toEntity(RepresentanteDTO request) {
    MedioContacto medioContacto = this.toEntity(request.medioDeContacto());
    return new Representante(
        request.nombre(),
        request.apellido(),
        medioContacto
    );
  }

  public Direccion toEntity(DireccionDTO direccionDTO, UbicacionDTO ubicacionDTO) {
    return new Direccion(new Ubicacion(ubicacionDTO.latitud(), ubicacionDTO.longitud()), direccionDTO.calle(),  direccionDTO.altura(),  direccionDTO.ciudad(),  direccionDTO.provincia(),  direccionDTO.pais());
  }

  public NecesidadResponse toResponse(Necesidad necesidad) {
    String periodo = necesidad.getPeriodo() != null ? necesidad.getPeriodo().toString() :  null;
    return new NecesidadResponse(
        necesidad.getId(),
        necesidad.getCantidadObjetivo(),
        necesidad.getProgresoObjetivo(),
        toResponse(necesidad.getSubcategoria()),
        necesidad.getDescripcion(),
        periodo,
        null,
        necesidad.getFechaVencimiento()
    );
  }

  public FotoDTO toDTO(Foto foto) { // No se puede renombrar a 'toResponse'.
    return  foto != null ? new FotoDTO(
        foto.getUrlFoto(),
        foto.getDescripcionFoto()
    ) : null;
  }

  private List<RepresentanteDTO>  toResponse(List<Representante> representantes) {
    return representantes.stream()
        .map(rep -> new RepresentanteDTO(
            rep.getNombre(), rep.getApellido(), this.toResponse(rep.getMedioContacto()), rep.getId()))
        .toList();
  }

  private MedioContactoDTO toResponse(MedioContacto medioContacto) {
    return new MedioContactoDTO(medioContacto.getTipo().toString(), medioContacto.getValor());
  }

  private MedioContacto toEntity(MedioContactoDTO request) {
    return new MedioContacto(
        request.valor(),
        TipoMedioContacto.valueOf(request.tipo().toUpperCase())
    );
  }

  private SubcategoriaDTO toResponse(Subcategoria subcategoria) {
    return new SubcategoriaDTO(
        subcategoria.getNombre(),
        toResponse(subcategoria.getCategoria()),
        subcategoria.getUnidadDePeso() != null ? subcategoria.getUnidadDePeso().toString() : null);
  }

  private CategoriaDTO toResponse(Categoria categoria) {
    return new CategoriaDTO(
        categoria.getNombre(),
        categoria.getTipoDeProducto().toString()
    );
  }

  private DireccionDTO toResponse(Direccion direccion){
    return new DireccionDTO(
        direccion.getCalle(),
        direccion.getAltura(),
        direccion.getCiudad(),
        direccion.getProvincia(),
        direccion.getPais()
    );
  }

  private UbicacionDTO toResponse(Ubicacion ubicacion){
    return new UbicacionDTO(
        ubicacion.getLatitud(),
        ubicacion.getLongitud()
    );
  }
}
