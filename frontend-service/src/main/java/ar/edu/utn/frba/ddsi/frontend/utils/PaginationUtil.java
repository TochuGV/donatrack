package ar.edu.utn.frba.ddsi.frontend.utils;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
@Component("paginationUtil")
public class PaginationUtil {

  // Record para representar cada elemento a dibujar (un número o los puntos suspensivos)
  public record PageItem(Integer pageNumber, boolean isEllipsis, boolean isCurrent) {}

  public List<PageItem> build(int currentPage, int totalPages, int maxPagesVisible) {
    List<PageItem> items = new ArrayList<>();
    if (totalPages <= 0) return items;

    int halfVisible = maxPagesVisible / 2;
    int startPage = Math.max(0, Math.min(currentPage - halfVisible, totalPages - maxPagesVisible));
    int endPage = Math.min(totalPages - 1, Math.max(currentPage + halfVisible, maxPagesVisible - 1));

    // 1. Primera página y elipsis
    if (startPage > 0) {
      items.add(new PageItem(0, false, false));
      if (startPage > 1) {
        items.add(new PageItem(null, true, false));
      }
    }

    // 2. Rango dinámico central
    for (int i = startPage; i <= endPage; i++) {
      items.add(new PageItem(i, false, i == currentPage));
    }

    // 3. Última página y elipsis
    if (endPage < totalPages - 1) {
      if (endPage < totalPages - 2) {
        items.add(new PageItem(null, true, false));
      }
      items.add(new PageItem(totalPages - 1, false, false));
    }

    return items;
  }
}
