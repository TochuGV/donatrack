package ar.edu.utn.frba.ddsi.incentivos.grpc;

import ar.edu.utn.frba.ddsi.grpccontracts.incentivos.IncentivosInternalServiceGrpc;
import ar.edu.utn.frba.ddsi.grpccontracts.incentivos.NovedadDonacionesProto;
import ar.edu.utn.frba.ddsi.grpccontracts.incentivos.ReferenciaExternaProto;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.ReferenciaExternaDTO ;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NovedadDonacionesDTO;
import ar.edu.utn.frba.ddsi.incentivos.mappers.GrpcDataMapper;
import ar.edu.utn.frba.ddsi.incentivos.services.DonacionService;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class IncentivosGrpcService extends IncentivosInternalServiceGrpc.IncentivosInternalServiceImplBase {

  private final DonanteService donanteService;
  private final DonacionService donacionService;
  private final GrpcDataMapper grpcDataMapper;

  @Override
  @Transactional
  @PreAuthorize("hasAnyAuthority('SERV_ENVIAR_DONANTE')")
  public void enviarDonante(
      ReferenciaExternaProto request,
      StreamObserver<Empty> responseObserver) {
    try {
      MedioContactoDTO medioContacto = request.hasMedioContacto()
          ? new MedioContactoDTO(
          request.getMedioContacto().getTipo(),
          request.getMedioContacto().getValor())
          : null;

      ReferenciaExternaDTO dto = new ReferenciaExternaDTO(
          request.getId(),
          request.getTipoDonante(),
          request.getNombre(),
          medioContacto
      );

      this.donanteService.recibirNuevoDonante(dto);

      responseObserver.onNext(Empty.getDefaultInstance());
      responseObserver.onCompleted();
      log.debug("Nuevo donante recibido vía gRPC | donanteId={} tipoDonante={}",
          request.getId(), request.getTipoDonante());
    } catch (Exception e) {
      log.error("Error gRPC registrando donante en incentivos | donanteId={} tipoDonante={} mensaje={}",
          request.getId(), request.getTipoDonante(), e.getMessage(), e);
      responseObserver.onError(Status.INTERNAL
          .withDescription("Error al registrar donante en incentivos: " + e.getMessage())
          .asRuntimeException());
    }
  }

  @Override
  @Transactional
  @PreAuthorize("hasAnyAuthority('SERV_ENVIAR_DONACIONES')")
  public void enviarDonaciones(
      NovedadDonacionesProto request,
      StreamObserver<Empty> responseObserver) {
    try {
      int cantidad;
      if (request.getDonacionesCount() > 0) {
        List<DonacionResponse> donaciones = request.getDonacionesList().stream()
            .map(this.grpcDataMapper::mapToDto)
            .toList();
        cantidad = donaciones.size();
        this.donacionService.recibirDonaciones(donaciones);
      } else {
        NovedadDonacionesDTO dto = new NovedadDonacionesDTO(request.getIdsList());
        cantidad = request.getIdsCount();
        this.donacionService.recibirNovedad(dto);
      }

      responseObserver.onNext(Empty.getDefaultInstance());
      responseObserver.onCompleted();
      log.info("Novedad de donaciones recibida vía gRPC | cantidad={}", cantidad);
    } catch (Exception e) {
      log.error("Error gRPC procesando novedad de donaciones en incentivos | cantidad={} mensaje={}",
          request.getDonacionesCount() > 0 ? request.getDonacionesCount() : request.getIdsCount(), e.getMessage(), e);
      responseObserver.onError(Status.INTERNAL
          .withDescription("Error al procesar novedad de donaciones en incentivos: " + e.getMessage())
          .asRuntimeException());
    }
  }
}
