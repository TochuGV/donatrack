package ar.edu.utn.frba.ddsi.common.dto.pageable;

import java.util.List;
import org.springframework.data.domain.Slice;

public record SliceResponse<T>(
    List<T> content,
    int number,
    int size,
    boolean hasNext,
    boolean first,
    boolean last
) {
  public static <T> SliceResponse<T> from(Slice<T> slice) {
    return new SliceResponse<>(
        slice.getContent(),
        slice.getNumber(),
        slice.getSize(),
        slice.hasNext(),
        slice.isFirst(),
        slice.isLast()
    );
  }
}
