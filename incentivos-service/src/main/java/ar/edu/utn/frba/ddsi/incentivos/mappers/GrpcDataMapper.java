package ar.edu.utn.frba.ddsi.incentivos.mappers;

import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.DonacionResponseProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.LoteDeDonacionProto;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.LoteDeDonacionDTO;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class GrpcDataMapper {
  public DonacionResponse mapToDto(DonacionResponseProto proto) {
    LoteDeDonacionDTO loteDto = null;
    if (proto.hasLote()) {
      LoteDeDonacionProto loteProto = proto.getLote();
      loteDto = new LoteDeDonacionDTO(
          loteProto.getIdLote(),
          loteProto.getDescripcion(),
          loteProto.hasIdDonanteHumano() ? loteProto.getIdDonanteHumano() : null,
          loteProto.hasIdDonanteJuridico() ? loteProto.getIdDonanteJuridico() : null
      );
    }

    LocalDateTime fechaRegistro = !proto.getFechaRegistro().isEmpty()
        ? LocalDateTime.parse(proto.getFechaRegistro())
        : null;

    return new DonacionResponse(
        proto.getIdDonacion(),
        loteDto,
        proto.getCategoria(),
        proto.getSubcategoria(),
        proto.getCantidad(),
        proto.getUnidadDeMedida(),
        proto.getEstadoDonacion(),
        fechaRegistro
    );
  }
}
