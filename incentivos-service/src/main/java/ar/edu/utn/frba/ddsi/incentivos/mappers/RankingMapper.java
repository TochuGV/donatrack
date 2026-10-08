package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.AnioRegistradoResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.PosicionRankingDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.PosicionRankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.RankingMensual;
import java.util.Map;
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

  public RankingResponse toResponse(RankingMensual ranking) {
    List<PosicionRankingDTO> posicionesDTO = ranking.obtenerPosiciones()
        .stream()
        .map(this::toResponse)
        .toList();

    return new RankingResponse(ranking.getId(), ranking.getFecha(), posicionesDTO, ranking.cantidadDonantesActivos(), ranking.cantidadMisionesCompletadas());
  }

  public PosicionRankingResponse toResponse(List<PosicionRanking> topTresDonantes, PosicionRanking posicionDonante, String mensajePersonalizado){
    return new PosicionRankingResponse(
        topTresDonantes.stream().map(this::toResponse).toList(),
        this.toResponse(posicionDonante),
        mensajePersonalizado
    );
  }

  public AnioRegistradoResponse toResponse(Integer anio, List<Integer> meses){
    return new AnioRegistradoResponse(
        anio,
        meses
    );
  }

  private PosicionRankingDTO toResponse(PosicionRanking posicion) {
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
