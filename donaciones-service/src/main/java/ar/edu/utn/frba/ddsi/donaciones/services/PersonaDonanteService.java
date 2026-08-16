package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.DonanteContactoResponseDTO;

public interface PersonaDonanteService {
  DonanteContactoResponseDTO findContacto(String tipo, Long id);
  void notificarDonantesInactivos();
}
