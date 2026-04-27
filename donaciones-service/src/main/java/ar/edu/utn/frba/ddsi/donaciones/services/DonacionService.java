package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ItemBienDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.CargaUnica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;

import java.util.List;

public interface DonacionService {
  List<DonacionResponse> registrarCarga(Long idDonante, String descripcion, List<ItemBien> itemBienes);
  List<DonacionResponse> getAllDonaciones();
  //List<DonacionResponse> getDonacionesPorIdDonante(long idDonante);
  List<DonacionResponse> getAllFilteredDonaciones(FiltrosDonacion filtros);
  DonacionResponse getDonacionPorId(Long idDonacion);
  DonacionResponse cambiarEstadoDonacionPorId(Long idDonacion, EstadoDonacion nuevoEstado);
  DonacionResponse deleteById(Long idDonacion);
  Long getIdDonantePorIdDonacion(Long idDonacion);
}
