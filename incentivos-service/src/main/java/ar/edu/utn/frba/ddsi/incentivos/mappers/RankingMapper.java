package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.AnioRegistradoResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.PosicionRankingDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.PosicionRankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.RankingMensual;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RankingMapper {
  public RankingMensual toEntity(RankingRequest rankingDTO) {
    return new RankingMensual(rankingDTO.fecha());
  }

  public PosicionRanking toEntity(PosicionRankingDTO posicionDTO, Donante donante, RankingMensual rankingMensual) {
    return new PosicionRanking(
            donante,
            posicionDTO.cantidadMisionesCompletadas(),
            posicionDTO.posicion(),
            rankingMensual
    );
  }

  public RankingResponse toResponse(RankingMensual ranking, Page<PosicionRanking> paginaRanking) {
    Page<PosicionRankingDTO> paginaPosicionesDTO = paginaRanking.map(this::toResponse);

    return new RankingResponse(ranking.getId(), ranking.getFecha(), PageResponse.from(paginaPosicionesDTO), ranking.cantidadDonantesActivos(), ranking.cantidadMisionesCompletadas());
  }

  public PosicionRankingResponse toResponse(List<PosicionRanking> topTresDonantes, PosicionRanking posicionDonante, String mensajePersonalizado){
    return new PosicionRankingResponse(
        topTresDonantes.stream().map(this::toResponse).toList(),
        posicionDonante != null ? this.toResponse(posicionDonante) : null,
        mensajePersonalizado
    );
  }

  public AnioRegistradoResponse toResponse(Integer anio, List<Integer> meses){
    return new AnioRegistradoResponse(
        anio,
        meses
    );
  }

  public PosicionRankingDTO toResponse(PosicionRanking posicion) {
    return new PosicionRankingDTO(
        posicion.getDonante().getId(),
        posicion.getDonante().getTipoDonante(),
        posicion.getDonante().getNombre(),
        posicion.getDonante().getCategoriaActual().getNombre(),
        posicion.getCantidadMisionesCompletadas(),
        posicion.getPosicion()
    );
  }


}
