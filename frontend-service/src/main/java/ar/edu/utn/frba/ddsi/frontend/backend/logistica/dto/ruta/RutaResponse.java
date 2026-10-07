package ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta;


import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.medida.MedidaDTO;
import java.time.LocalDateTime;
import java.util.List;

public record RutaResponse(
    String id,
    List<ParadaDTO> paradas,
    List<RegistroEstadoRutaDTO> historialEstadosRuta,
    CamionResponse camionAsociado,
    MedidaDTO distancia,
    Integer duracionEnMinutos,
    LocalDateTime tiempoInicioEstimado,
    LocalDateTime tiempoFinalEstimado
) {}
