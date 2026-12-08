package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.ranking;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public record RankingRequest(
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    LocalDate fecha,
    @NotNull(message = "Se debe especificar las posiciones")
    List<PosicionRankingDTO> posiciones
) {}
