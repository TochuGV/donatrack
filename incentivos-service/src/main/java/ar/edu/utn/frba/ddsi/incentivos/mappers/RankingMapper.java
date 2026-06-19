package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.PosicionRankingDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingDTO;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.RankingMensual;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class RankingMapper {
  public RankingMensual toEntity(RankingDTO rankingDTO) {
    List<PosicionRanking> posiciones = rankingDTO.posiciones()
        .stream()
        .map(this::toEntity)
        .toList();

    return new RankingMensual(rankingDTO.fecha(), posiciones);
  }

  private PosicionRanking toEntity(PosicionRankingDTO posicionDTO) {
    return new PosicionRanking(posicionDTO.idDonante(),
        posicionDTO.cantidadMisionesCompletadas(),
        posicionDTO.posicion());
  }

  public RankingDTO toResponse(RankingMensual ranking) {
    List<PosicionRankingDTO> posicionesDTO = ranking.obtenerPosiciones()
        .stream()
        .map(this::toResponse)
        .toList();

    return new RankingDTO(ranking.getFecha(), posicionesDTO);
  }

  private PosicionRankingDTO toResponse(PosicionRanking posicion) {
    return new PosicionRankingDTO(
        posicion.getIdDonante(),
        posicion.getCantidadMisionesCompletadas(),
        posicion.getPosicion()
    );
  }
}
