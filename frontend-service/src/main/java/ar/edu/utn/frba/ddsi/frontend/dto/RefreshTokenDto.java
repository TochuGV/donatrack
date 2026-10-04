package ar.edu.utn.frba.ddsi.frontend.dto;

import lombok.Builder;


@Builder
public record RefreshTokenDto(
    String refreshToken
) {
}
