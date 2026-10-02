package ar.edu.utn.frba.ddsi.autenticacion.services;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;

public interface LoginService {
  Usuario authenticate(String nombre, String contrasenia);
  String generateAccessToken(Usuario usuario);
  String generateRefreshToken(String nombre);
  String generateAccessTokenByName(String nombre);
}
