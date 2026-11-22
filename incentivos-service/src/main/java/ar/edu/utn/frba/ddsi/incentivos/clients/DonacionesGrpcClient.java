package ar.edu.utn.frba.ddsi.incentivos.clients;


import ar.edu.utn.frba.ddsi.common.exceptions.BadGatewayException;
import ar.edu.utn.frba.ddsi.common.utils.SystemJwtGenerator;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.DonacionResponseProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.DonacionesIdsProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.DonacionesInternalServiceGrpc;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.ListaDonacionesResponse;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.LoteDeDonacionProto;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.LoteDeDonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.mappers.GrpcDataMapper;
import io.grpc.Metadata;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.MetadataUtils;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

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

  public List<DonacionResponse> buscarPorIds(List<Long> ids) {
    if (ids == null || ids.isEmpty()) {
      return Collections.emptyList();
    }

    String token = SystemJwtGenerator.generarToken(
        "sistema-incentivos",
        List.of("SERV_VER_DONACION"),
        secret
    );

    Metadata headers = new Metadata();
    headers.put(AUTHORIZATION_KEY, "Bearer " + token);

    DonacionesIdsProto request = DonacionesIdsProto.newBuilder()
        .addAllIds(ids)
        .build();

    try {
      ListaDonacionesResponse response = donacionesStub
          .withInterceptors(MetadataUtils.newAttachHeadersInterceptor(headers))
          .buscarDonacionesPorIds(request);

      List<DonacionResponse> resultado = response.getDonacionesList().stream()
          .map(mapper::mapToDto)
          .toList();
      log.info("Donaciones obtenidas por gRPC desde donaciones-service | solicitadas={} encontradas={}",
          ids.size(), resultado.size());
      return resultado;
    } catch (StatusRuntimeException e) {
      log.error("Error gRPC obteniendo donaciones desde donaciones-service | solicitadas={} status={} mensaje={}",
          ids.size(), e.getStatus().getCode(), e.getStatus().getDescription(), e);
      throw new BadGatewayException(
          "Error al obtener donaciones nuevas: " + e.getStatus().getDescription());
    }
  }

}