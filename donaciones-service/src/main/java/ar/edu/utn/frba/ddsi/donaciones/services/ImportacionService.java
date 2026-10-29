package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ImportacionResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ImportacionService {
  ImportacionResponse importar(MultipartFile archivo);
}
