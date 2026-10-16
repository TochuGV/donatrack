package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.entrega;


import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.direccion.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.direccion.UbicacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.medida.MedidaDTO;
import java.util.List;

public record EntregaResponse(
    String id,
    UbicacionDTO ubicacion,
    DireccionDTO direccion,
    List<DonacionDTO> donaciones,
    MedidaDTO peso,
    MedidaDTO volumen,
    List<RegistroEstadoEntregaDTO> historialRegistroEstadoEntrega
) {}
