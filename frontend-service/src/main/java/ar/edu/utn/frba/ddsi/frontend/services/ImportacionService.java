package ar.edu.utn.frba.ddsi.frontend.services;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaDonante.ImportacionResponse;

public interface ImportacionService {
  ImportacionResponse importar(String filePath);
}
