package ar.edu.utn.frba.ddsi.common.dto.pageable;

import java.util.List;
import org.springframework.data.domain.Page;

//import org.springframework.data.domain.Page;
public record PageResponse<T>(
    List<T> content,
    int number,
    int size,
    int totalPages,
    long totalElements,
    boolean first,
    boolean last
) {
  public static <T> PageResponse<T> from(Page<T> page) {
    return new PageResponse<>(
        page.getContent(),
        page.getNumber(),
        page.getSize(),
        page.getTotalPages(),
        page.getTotalElements(),
        page.isFirst(),
        page.isLast()
    );
  }
  //Esto es para mapear una page a un page response, ahora cada controller esta devolviendo page response
}