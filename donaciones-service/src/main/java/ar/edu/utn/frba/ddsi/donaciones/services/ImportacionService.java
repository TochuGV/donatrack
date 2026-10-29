package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ImportacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.LoteImportacionEvent;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImportacionService {
  ImportacionResponse importar(MultipartFile archivo);
  void procesarLote(LoteImportacionEvent lote);
  List<ImportacionResponse> findAll();
}
