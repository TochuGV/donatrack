package ar.edu.utn.frba.ddsi.autenticacion.services;

import ar.edu.utn.frba.ddsi.autenticacion.dto.AuthResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.LoginRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.RefreshRequest;

public interface LoginService {
  AuthResponse authenticate(LoginRequest request);
  AuthResponse refresh(RefreshRequest request);
}
