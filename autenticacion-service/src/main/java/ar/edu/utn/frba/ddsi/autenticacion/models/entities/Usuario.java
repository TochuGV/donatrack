package ar.edu.utn.frba.ddsi.autenticacion.models.entities;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "Usuario")
public class Usuario {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre", columnDefinition = "VARCHAR(50)", nullable = false, unique = true)
  private String nombre;

  @Column(name = "contrasenia", columnDefinition = "VARCHAR(100)", nullable = false)
  private String contrasenia;

  @Enumerated(EnumType.STRING)
  @Column(name = "rol", columnDefinition = "VARCHAR(20)", nullable = false)
  private Rol rol;

  public Usuario(String nombre, String contrasenia, Rol rol) {
    this.nombre = nombre;
    this.contrasenia = contrasenia;
    this.rol = rol;
  }

  public Set<Permiso> obtenerPermisos() {
    return rol.getPermisos();
  }
}
