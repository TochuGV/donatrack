package ar.edu.utn.frba.ddsi.donaciones.grpc;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CambioEstadoDonacionesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.ContactoEntregaDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.donaciones.mappers.GrpcDataMapper;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.EntregaService;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.ContactoEntregaProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.DireccionProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.DonacionResponseProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.DonacionesIdsProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.DonacionesInternalServiceGrpc;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.EntregaResponseProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.ListaDonacionesResponse;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.ListaEntregasResponse;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.LoteDeDonacionProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.MedioContactoProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.UbicacionProto;
import ar.edu.utn.frba.ddsi.grpccontracts.donaciones.CambioEstadoDonacionesProto;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.security.access.prepost.PreAuthorize;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class DonacionesGrpcService extends DonacionesInternalServiceGrpc.DonacionesInternalServiceImplBase {
  private final GrpcDataMapper mapper;
  private final EntregaService entregaService;
  private final DonacionService donacionService;
  private final Validator validator;

  @Override
  @Transactional(readOnly = true)
  @PreAuthorize("hasRole('ADMIN') or hasAnyAuthority('SERV_VER_ENTREGAS')")
  public void obtenerDonacionesDelDia(Empty request, StreamObserver<ListaEntregasResponse> responseObserver) {
    try {
      List<EntregaResponse> entregas = entregaService.obtenerEntregasDelDia();

      ListaEntregasResponse.Builder responseBuilder = ListaEntregasResponse.newBuilder();
      for (EntregaResponse entrega : entregas) {
        responseBuilder.addEntregas(mapper.mapToProto(entrega));
      }

      responseObserver.onNext(responseBuilder.build());
      responseObserver.onCompleted();
      log.info("Entregas del día servidas por gRPC | cantidad={}", entregas.size());

    } catch (Exception e) {
      log.error("Error gRPC obteniendo entregas del día | mensaje={}", e.getMessage(), e);
      responseObserver.onError(Status.INTERNAL
          .withDescription("Error al obtener las entregas del día: " + e.getMessage())
          .asRuntimeException());
    }
  }

  @Override
  @Transactional
  @PreAuthorize("hasAnyAuthority('SERV_EDITAR_DONACIONES')")
  public void cambiarEstadoDonaciones(
      CambioEstadoDonacionesProto request,
      StreamObserver<Empty> responseObserver) {
    try {
      CambioEstadoDonacionesRequest dto = new CambioEstadoDonacionesRequest(
          request.getDonacionesIdsList(),
          request.getNuevoEstado(),
          request.getMotivo()
      );

      Set<ConstraintViolation<CambioEstadoDonacionesRequest>> violaciones = validator.validate(dto);
      if (!violaciones.isEmpty()) {
        String detalle = violaciones.stream()
            .map(ConstraintViolation::getMessage)
            .collect(Collectors.joining(", "));
        log.warn("Solicitud gRPC de cambio de estado inválida | cantidad={} nuevoEstado={} detalle={}",
            request.getDonacionesIdsCount(), request.getNuevoEstado(), detalle);
        responseObserver.onError(Status.INVALID_ARGUMENT
            .withDescription(detalle)
            .asRuntimeException());
        return;
      }

      donacionService.cambiarEstadoDonacionesPorId(dto);

      responseObserver.onNext(Empty.getDefaultInstance());
      responseObserver.onCompleted();
      log.info("Estado de donaciones actualizado vía gRPC | cantidad={} nuevoEstado={}",
          request.getDonacionesIdsCount(), request.getNuevoEstado());

    } catch (Exception e) {
      log.error("Error gRPC actualizando estado de donaciones | cantidad={} nuevoEstado={} mensaje={}",
          request.getDonacionesIdsCount(), request.getNuevoEstado(), e.getMessage(), e);
      responseObserver.onError(Status.INTERNAL
          .withDescription("Error al actualizar estado de donaciones: " + e.getMessage())
          .asRuntimeException());
    }
  }

  @Override
  @Transactional(readOnly = true)
  @PreAuthorize("hasAnyAuthority('SERV_VER_DONACION')")
  public void buscarDonacionesPorIds(
      DonacionesIdsProto request,
      StreamObserver<ListaDonacionesResponse> responseObserver) {
    try {
      List<DonacionResponse> donaciones = this.donacionService.getAllById(request.getIdsList());

      ListaDonacionesResponse.Builder responseBuilder = ListaDonacionesResponse.newBuilder();
      for (DonacionResponse donacion : donaciones) {
        responseBuilder.addDonaciones(mapper.mapDonacionToProto(donacion));
      }

      responseObserver.onNext(responseBuilder.build());
      responseObserver.onCompleted();
      log.info("Donaciones por IDs servidas por gRPC | solicitadas={} encontradas={}",
          request.getIdsCount(), donaciones.size());
    } catch (Exception e) {
      log.error("Error gRPC obteniendo donaciones por IDs | solicitadas={} mensaje={}",
          request.getIdsCount(), e.getMessage(), e);
      responseObserver.onError(Status.INTERNAL
          .withDescription("Error al obtener donaciones por IDs: " + e.getMessage())
          .asRuntimeException());
    }
  }


}