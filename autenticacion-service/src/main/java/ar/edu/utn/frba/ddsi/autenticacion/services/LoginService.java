package ar.edu.utn.frba.ddsi.autenticacion.services;

import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.LoginRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.RefreshRequest;

public interface LoginService {
  AuthResponse authenticate(LoginRequest request);
  AuthResponse refresh(RefreshRequest request);
}
