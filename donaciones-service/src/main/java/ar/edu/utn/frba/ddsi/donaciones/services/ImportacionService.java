package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ImportacionResponse;

public interface ImportacionService {
  ImportacionResponse importar(String filePath);
}
