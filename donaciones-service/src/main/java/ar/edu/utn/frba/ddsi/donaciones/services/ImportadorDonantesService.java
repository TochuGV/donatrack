package ar.edu.utn.frba.ddsi.donaciones.services;

import org.apache.commons.csv.CSVRecord;

public interface ImportadorDonantesService {
  void importar(String filePath);
}
