package ar.edu.utn.frba.ddsi.incentivos.dto.ranking;

import java.util.List;

//Esto es para la pantalla de misiones donde te aparece el top 3 donantes, tu posicion, y un mensaje personalizado
public record PosicionRankingResponse(
    List<PosicionRankingDTO> topTresDonantes,
    PosicionRankingDTO posicionPropia,
    String mensajePersonalizado
) {
}
