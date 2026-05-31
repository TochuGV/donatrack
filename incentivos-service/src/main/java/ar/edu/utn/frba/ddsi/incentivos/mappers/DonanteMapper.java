package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Insignia;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DonanteMapper {
  public MisionCompletadaResponseDTO toResponse(Mision misionCompletada) {
    return new MisionCompletadaResponseDTO(
        misionCompletada.getTipo().toString(),
        misionCompletada.getCantidadObjetivo(),
        misionCompletada.getInsignia().getNombre()
    );
  }

  public InsigniaResponseDTO toResponse(Insignia insignia) {
    FotoDTO fotoDTO = new FotoDTO(insignia.getFoto().getDescripcion(), insignia.getFoto().getUrl());
    return new InsigniaResponseDTO(
        insignia.getNombre(),
        fotoDTO
    );
  }

  public MetricasDonanteResponseDTO toResponse(Donante donante) {
    List<MisionCompletadaResponseDTO> misionesCompletadasDTO = donante.obtenerMisionesCompletadas().stream().map(this::toResponse).toList();
    MisionEnProgresoDTO misionActual = new MisionEnProgresoDTO(
        donante.getProgresoActual().getMisionAsociada().getTipo().toString(),
        donante.getProgresoActual().obtenerPorcentajeProgreso());

    return new MetricasDonanteResponseDTO(
        donante.getCategoriaActual().getNombre(),
        misionActual,
        misionesCompletadasDTO
    );
  }
}
