package ar.edu.utn.frba.ddsi.logistica.clients;

import ar.edu.utn.frba.ddsi.common.utils.SystemJwtGenerator;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.ContactoEntregaProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.EntregaResponseProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.DonacionesInternalServiceGrpc;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.EntregaResponseProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.CambioEstadoDonacionesProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.ListaEntregasResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.direccion.DireccionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.direccion.UbicacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.DonacionEntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medioContacto.ContactoDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.medioContacto.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BadGateWayException;
import ar.edu.utn.frba.ddsi.logistica.mappers.GrpcDataMapper;
import com.google.protobuf.Empty;
import io.grpc.Metadata;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.MetadataUtils;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Slf4j
@Component
@RequiredArgsConstructor
public class DonacionesGrpcClient {
  private final GrpcDataMapper mapper;
  @GrpcClient("donaciones-service")
  private DonacionesInternalServiceGrpc.DonacionesInternalServiceBlockingStub donacionesStub;

  @Value("${jwt.secret}")
  private String secret;

  private static final Metadata.Key<String> AUTHORIZATION_KEY =
      Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER);

  private DonacionesInternalServiceGrpc.DonacionesInternalServiceBlockingStub stubConPermisos(
      List<String> permisos) {
    String token = SystemJwtGenerator.generarToken(
        "sistema-logistica",
        permisos,
        secret
    );

    Metadata headers = new Metadata();
    headers.put(AUTHORIZATION_KEY, "Bearer " + token);

    return donacionesStub.withInterceptors(MetadataUtils.newAttachHeadersInterceptor(headers));
  }

  public List<DonacionEntregaDTO> buscarEntregasDelDia() {
    try {
      ListaEntregasResponse response = stubConPermisos(List.of("SERV_VER_ENTREGAS"))
          .obtenerDonacionesDelDia(Empty.getDefaultInstance());

      return response.getEntregasList().stream()
          .map(mapper::mapToDto)
          .toList();

    } catch (StatusRuntimeException e) {
      throw new BadGateWayException(
          "Error gRPC al obtener las entregas del día: " + e.getStatus().getDescription());
    }
  }

  public void cambiarEstadoDonaciones(List<Long> ids, String nuevoEstado, String motivo) {
    CambioEstadoDonacionesProto request = CambioEstadoDonacionesProto.newBuilder()
        .addAllDonacionesIds(ids != null ? ids : List.of())
        .setNuevoEstado(nuevoEstado != null ? nuevoEstado : "")
        .setMotivo(motivo != null ? motivo : "")
        .build();

    try {
      stubConPermisos(List.of("SERV_EDITAR_DONACIONES"))
          .cambiarEstadoDonaciones(request);

      log.info("Estado de donación {} actualizado a {}", ids, nuevoEstado);
    } catch (StatusRuntimeException e) {
      throw new BadGateWayException(
          "Error al actualizar estado de donación " + ids + " : " + e.getStatus().getDescription());
    }
  }


}