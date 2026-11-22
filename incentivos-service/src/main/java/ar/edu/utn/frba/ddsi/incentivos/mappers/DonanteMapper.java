package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.InsigniaObtenida;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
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

  public MisionCompletadaResponse toResponse(MisionCompletada misionCompletada) {
    return new MisionCompletadaResponse(
        misionCompletada.getMision().getTipo().toString(),
        misionCompletada.getMision().getCantidadObjetivo(),
        misionCompletada.getFechaCompletada(),
        misionCompletada.getMision().getInsignia().getNombre()
    );
  }

  public InsigniaResponse toResponse(InsigniaObtenida insigniaObtenida) {
    ImagenDTO imagenDTO = null;
    if (insigniaObtenida.getImagen() != null) imagenDTO = new ImagenDTO(insigniaObtenida.getImagen().getDescripcion(), insigniaObtenida.getImagen().getUrl());
    return new InsigniaResponse(
        insigniaObtenida.getInsignia().getNombre(),
        imagenDTO
    );
  }

  public MetricasDonanteResponse toMetricasResponse(Donante donante) {
    List<MisionCompletadaResponse> misionesCompletadasDTO = donante.obtenerMisionesCompletadas().stream().map(this::toResponse).toList();
    Mision mision =  donante.getProgresoActual().getMisionAsociada();
    Mision misionAnt = donante.getCategoriaActual().obtenerMisionAnterior(mision);
    List<Mision> misionesSig = donante.getCategoriaActual().obtenerMisionesSiguientes(mision);
    return new MetricasDonanteResponse(
        donante.getId(),
        donante.getNombre(),
        donante.getCategoriaActual().getNombre(),
        misionAnt != null ? this.toDto(misionAnt, null) : null,
        this.toDto(mision, donante.getProgresoActual().obtenerPorcentajeProgreso()),
        misionesSig != null ? misionesSig.stream().map(misionSig -> this.toDto(misionSig,null)).toList() : null,
        misionesCompletadasDTO
    );
  }

  public DonanteResponse toResponse(Donante donante) {
    List<MisionCompletadaResponse> misionesCompletadasDTO = donante.obtenerMisionesCompletadas().stream().map(this::toResponse).toList();
    return new DonanteResponse(
        donante.getId(),
        donante.getTipoDonante(),
        donante.getNombre(),
        misionesCompletadasDTO
    );
  }

  private MisionEnProgresoDTO toDto (Mision mision, Double progreso) {
    return new MisionEnProgresoDTO(
        mision.getTipo().toString(),
        mision.obtenerDescripcion(),
        mision.getCantidadObjetivo(),
        progreso
    );
  }
}
