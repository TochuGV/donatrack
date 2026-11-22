package ar.edu.utn.frba.ddsi.donaciones.clients;

import ar.edu.utn.frba.ddsi.common.utils.SystemJwtGenerator;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.NovedadDonacionesDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ReferenciaExternaRequest;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BadGatewayException;
import ar.edu.utn.frba.ddsi.grpccontracts.incentivos.IncentivosInternalServiceGrpc;
import ar.edu.utn.frba.ddsi.grpccontracts.incentivos.MedioContactoProto;
import ar.edu.utn.frba.ddsi.grpccontracts.incentivos.NovedadDonacionesProto;
import ar.edu.utn.frba.ddsi.grpccontracts.incentivos.ReferenciaExternaProto;
import io.grpc.Metadata;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.MetadataUtils;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Component
public class IncentivosGrpcClient {

  @GrpcClient("incentivos-service")
  private IncentivosInternalServiceGrpc.IncentivosInternalServiceBlockingStub incentivosStub;

  @Value("${jwt.secret}")
  private String secret;

  private static final Metadata.Key<String> AUTHORIZATION_KEY =
      Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER);

  private IncentivosInternalServiceGrpc.IncentivosInternalServiceBlockingStub stubConPermisos(
      List<String> permisos) {
    String token = SystemJwtGenerator.generarToken(
        "sistema-donaciones",
        permisos,
        secret
    );

    Metadata headers = new Metadata();
    headers.put(AUTHORIZATION_KEY, "Bearer " + token);

    return incentivosStub.withInterceptors(MetadataUtils.newAttachHeadersInterceptor(headers));
  }

  public void enviarDonaciones(NovedadDonacionesDTO request) {
    if (request == null || request.ids() == null || request.ids().isEmpty()) {
      return;
    }

    if (TransactionSynchronizationManager.isSynchronizationActive()
        && TransactionSynchronizationManager.isActualTransactionActive()) {
      TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
        @Override
        public void afterCommit() {
          try {
            ejecutarEnvioDonaciones(request);
          } catch (BadGatewayException e) {
            log.warn("No se pudo notificar novedad de donaciones a incentivos tras commit | cantidad={} mensaje={}",
                request.ids().size(), e.getMessage());
          }
        }
      });
      return;
    }

    ejecutarEnvioDonaciones(request);
  }

  private void ejecutarEnvioDonaciones(NovedadDonacionesDTO request) {
    NovedadDonacionesProto proto = NovedadDonacionesProto.newBuilder()
        .addAllIds(request.ids())
        .build();

    try {
      stubConPermisos(List.of("SERV_ENVIAR_DONACIONES"))
          .enviarDonaciones(proto);
      log.info("Novedad de donaciones enviada por gRPC a incentivos | cantidad={}",
          request.ids().size());
    } catch (StatusRuntimeException e) {
      log.error("Error gRPC notificando progreso de donaciones a incentivos | cantidad={} status={} mensaje={}",
          request.ids().size(), e.getStatus().getCode(), e.getStatus().getDescription(), e);
      throw new BadGatewayException(
          "Error al intentar notificar al servicio de incentivos sobre un nuevo progreso de donacion : "
              + e.getStatus().getDescription());
    }
  }

  public void enviarDonante(ReferenciaExternaRequest request) {
    ReferenciaExternaProto.Builder builder = ReferenciaExternaProto.newBuilder()
        .setId(request.id() != null ? request.id() : 0L)
        .setTipoDonante(request.tipoDonante() != null ? request.tipoDonante() : "")
        .setNombre(request.nombre() != null ? request.nombre() : "");

    if (request.medioContacto() != null) {
      builder.setMedioContacto(
          MedioContactoProto.newBuilder()
              .setTipo(request.medioContacto().tipo() != null ? request.medioContacto().tipo() : "")
              .setValor(request.medioContacto().valor() != null ? request.medioContacto().valor() : "")
              .build()
      );
    }

    try {
      stubConPermisos(List.of("SERV_ENVIAR_DONANTE"))
          .enviarDonante(builder.build());
      log.debug("Nuevo donante sincronizado por gRPC con incentivos | donanteId={} tipoDonante={}",
          request.id(), request.tipoDonante());
    } catch (StatusRuntimeException e) {
      log.debug("Error gRPC registrando donante en incentivos | donanteId={} tipoDonante={} status={} mensaje={}",
          request.id(), request.tipoDonante(), e.getStatus().getCode(), e.getStatus().getDescription(), e);
      throw new BadGatewayException(
          "Error al intentar registrar un donante al servicio de incentivos : "
              + e.getStatus().getDescription());
    }
  }
}