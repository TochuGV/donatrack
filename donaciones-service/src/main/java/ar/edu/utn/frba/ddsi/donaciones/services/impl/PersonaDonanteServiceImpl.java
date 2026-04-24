package ar.edu.utn.frba.ddsi.donaciones.services.impl;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.DonanteImportDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.*;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class PersonaDonanteServiceImpl implements PersonaDonanteService {

  /*
  public void procesarDonanteImportado(DonanteImportDTO donanteDTO) {

    PersonaDonante donanteExistente = this.buscarPorEmail(donanteDTO.email());
    PersonaDonante donanteImportado = this.parsearDonanteDTO(donanteDTO);

    if (donanteExistente != null) {
      //actualizar(donanteExistente, donanteImportado); TODO: habria que procesar el dto antes
    } else {
      //crearDonante(donanteImportado); TODO: habria que procesar el dto antes
    }
  }
   */

  private List<PersonaDonante> donantesGuardados = new ArrayList<>(); // Simulacion de almacenamiento, para simular validaciones

  private PersonaDonante buscarPorMedioContacto(String valor) {
    return donantesGuardados.stream()
            .filter(donante -> donante.getListaMediosContacto().stream()
                    .anyMatch(medio -> medio.getValor().equalsIgnoreCase(valor))
            )
            .findFirst()
            .orElse(null);
  }

  @Override
  public List<PersonaDonante> obtenerTodos() {
    return Collections.unmodifiableList(this.donantesGuardados);
    // En el futuro, esta lista no va a existir en este archivo.
    // Se va a reemplazar por un  del repositorio apropiado.
  }

  @Override
  public PersonaDonante obtenerPorMedioContacto(String valor) {
    PersonaDonante donante = buscarPorMedioContacto(valor);
    if (donante == null) {
      throw new IllegalArgumentException("No se encontró ningún donante asociado al contacto: " + valor);
    }
    return donante;
  }

  private void validarContactosUnicos(List<MedioContacto> contactos) {
    for (MedioContacto medio : contactos) {
      if (buscarPorMedioContacto(medio.getValor()) != null) {
        throw new IllegalArgumentException("El medio de contacto '" + medio.getValor() + "' ya se encuentra registrado por otro donante");
      }
    } // Ver si es necesario utilizar 'for' o es mejor 'filter' o algo así.
  }

  @Override
  public void crearHumana(PersonaHumana humana /* Acá iría un DTO creo */) {
    validarContactosUnicos(humana.getListaMediosContacto());
    this.donantesGuardados.add(humana);
  }

  @Override
  public void crearJuridica(PersonaJuridica juridica /* Acá iría un DTO creo */) {
    validarContactosUnicos(juridica.getListaMediosContacto());
    this.donantesGuardados.add(juridica);
  }

  @Override
  public void actualizarPorMedioContacto(String valor, PersonaDonante datosNuevos /* Acá iría un DTO */ ) {
    PersonaDonante donante = obtenerPorMedioContacto(valor); // PUEDE SER CUALQUIER MEDIO DE CONTACTO.
    // Falta toda la lógica de actualización según los campos.
  }

  @Override
  public void darDeBajaPorMedioContacto(String valor) {
    PersonaDonante donante = obtenerPorMedioContacto(valor);
    this.donantesGuardados.remove(donante); // Lógica a reemplazar en el futuro.
  }
}