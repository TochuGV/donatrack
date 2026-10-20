package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor //Lo necesito para un metodo en bien para instanciar uno
public class Foto {

  @Column(name="urlFoto",  columnDefinition = "VARCHAR(100)")
  private String urlFoto;

  @Column(name="descripcionFoto",  columnDefinition = "TEXT")
  private String descripcionFoto;


  public boolean tieneUrl() {
    return urlFoto != null && !urlFoto.isBlank();
  }

}
