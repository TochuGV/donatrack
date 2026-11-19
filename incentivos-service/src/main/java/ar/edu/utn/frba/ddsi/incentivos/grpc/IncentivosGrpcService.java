package ar.edu.utn.frba.ddsi.incentivos.grpc;

import ar.edu.utn.frba.ddsi.grpccontracts.incentivos.IncentivosInternalServiceGrpc;
import ar.edu.utn.frba.ddsi.grpccontracts.incentivos.NovedadDonacionesProto;
import ar.edu.utn.frba.ddsi.grpccontracts.incentivos.ReferenciaExternaProto;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.ReferenciaExternaDTO ;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NovedadDonacionesDTO;
import ar.edu.utn.frba.ddsi.incentivos.services.DonacionService;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

@GrpcService
@RequiredArgsConstructor
public class IncentivosGrpcService extends IncentivosInternalServiceGrpc.IncentivosInternalServiceImplBase {

  private final DonanteService donanteService;
  private final DonacionService donacionService;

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
    } catch (Exception e) {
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
      NovedadDonacionesDTO dto = new NovedadDonacionesDTO(request.getIdsList());

      this.donacionService.recibirNovedad(dto);

      responseObserver.onNext(Empty.getDefaultInstance());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(Status.INTERNAL
          .withDescription("Error al procesar novedad de donaciones en incentivos: " + e.getMessage())
          .asRuntimeException());
    }
  }
}
