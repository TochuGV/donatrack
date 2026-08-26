package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.InsigniaObtenida;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.MisionCompletada;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DonanteMapper {

  public Donante toEntity(ReferenciaExternaDTO referenciaDTO, Categoria categoriaInicial) {
    return new Donante(
      referenciaDTO.id(),
      TipoDonante.valueOf(referenciaDTO.tipoDonante()),
      referenciaDTO.nombre(),
      this.toEntity(referenciaDTO.medioContacto()),
      categoriaInicial
    );
  }

  private MedioContacto toEntity(MedioContactoDTO medioContactoDTO){
    return new MedioContacto(
      medioContactoDTO.valor(),
      TipoMedioContacto.valueOf(medioContactoDTO.tipo())
    );
  }

  public MisionCompletadaResponseDTO toResponse(MisionCompletada misionCompletada) {
    return new MisionCompletadaResponseDTO(
        misionCompletada.getMision().getTipo().toString(),
        misionCompletada.getMision().getCantidadObjetivo(),
        misionCompletada.getFechaCompletada(),
        misionCompletada.getMision().getInsignia().getNombre()
    );
  }

  public InsigniaResponseDTO toResponse(InsigniaObtenida insigniaObtenida) {
    ImagenDTO imagenDTO = null;
    if (insigniaObtenida.getImagen() != null) imagenDTO = new ImagenDTO(insigniaObtenida.getImagen().getDescripcion(), insigniaObtenida.getImagen().getUrl());
    return new InsigniaResponseDTO(
        insigniaObtenida.getInsignia().getNombre(),
        imagenDTO
    );
  }

  public MetricasDonanteResponseDTO toMetricasResponse(Donante donante) {
    List<MisionCompletadaResponseDTO> misionesCompletadasDTO = donante.obtenerMisionesCompletadas().stream().map(this::toResponse).toList();
    MisionEnProgresoDTO misionActual = new MisionEnProgresoDTO(
        donante.getProgresoActual().getMisionAsociada().getTipo().toString(),
        donante.getProgresoActual().obtenerPorcentajeProgreso());

    return new MetricasDonanteResponseDTO(
        donante.getId(),
        donante.getNombre(),
        donante.getCategoriaActual().getNombre(),
        misionActual,
        misionesCompletadasDTO
    );
  }

  public DonanteResponseDTO toResponse(Donante donante) {
    List<MisionCompletadaResponseDTO> misionesCompletadasDTO = donante.obtenerMisionesCompletadas().stream().map(this::toResponse).toList();
    return new DonanteResponseDTO(
        donante.getId(),
        donante.getNombre(),
        misionesCompletadasDTO
    );
  }
}
