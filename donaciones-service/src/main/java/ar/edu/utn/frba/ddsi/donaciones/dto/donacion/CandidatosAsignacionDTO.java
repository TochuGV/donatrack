package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;

public record CandidatosAsignacionDTO( //FIXME: Sin usos, borrar?
    Long idCandidatoAsignacion,
    Long idDonacion,
    List<RankingDTO> ranking,
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime fechaEjecucion,
    String descripcionDonacion
){}
