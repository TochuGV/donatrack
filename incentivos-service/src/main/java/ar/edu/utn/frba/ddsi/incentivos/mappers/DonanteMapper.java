package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.ReferenciaExterna;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.MisionCompletada;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DonanteMapper {
  public MisionCompletadaResponseDTO toResponse(MisionCompletada misionCompletada) {
    return new MisionCompletadaResponseDTO(
        misionCompletada.getMision().getTipo().toString(),
        misionCompletada.getMision().getCantidadObjetivo(),
        misionCompletada.getFechaCompletada(),
        misionCompletada.getMision().getInsignia().getNombre()
    );
  }

  public InsigniaResponseDTO toResponse(Insignia insignia) {
    FotoDTO fotoDTO = new FotoDTO(insignia.getFoto().getDescripcion(), insignia.getFoto().getUrl());
    return new InsigniaResponseDTO(
        insignia.getNombre(),
        fotoDTO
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

  public ReferenciaExterna toEntity(ReferenciaExternaDTO referenciaExternaDTO) {
    return new ReferenciaExterna(
            referenciaExternaDTO.id(),
            TipoDonante.valueOf(referenciaExternaDTO.tipoDonante().toUpperCase())
    );
  }
}
