package ar.edu.utn.frba.ddsi.frontend.storage;

import org.springframework.web.multipart.MultipartFile;

public interface AlmacenamientoService {

  String guardarImagen(MultipartFile archivo, CategoriaArchivo categoria);

  default String guardarImagen(MultipartFile archivo) {
    return guardarImagen(archivo, CategoriaArchivo.BIENES);
  }

  void eliminarImagen(String key);
}
