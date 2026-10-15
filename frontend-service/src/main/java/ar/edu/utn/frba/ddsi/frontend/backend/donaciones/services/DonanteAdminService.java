package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services;

import ar.edu.utn.frba.ddsi.frontend.users.admin.dto.DonanteBusquedaDTO;
import ar.edu.utn.frba.ddsi.frontend.users.admin.dto.PageDonantesResponse;
import ar.edu.utn.frba.ddsi.frontend.users.admin.mappers.DonacionRegistroViewMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DonanteAdminService {

  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final DonacionRegistroViewMapper viewMapper;

  public PageDonantesResponse buscarDonantes(String termino, int page, int size) {
    String lowerTerm = termino.toLowerCase();

    List<DonanteBusquedaDTO> candidatos = viewMapper.toDonanteBusquedaList(
            personaHumanaService.buscar(termino),
            personaJuridicaService.buscar(termino)
    );

    List<DonanteBusquedaDTO> ordenados = candidatos.stream()
            .sorted((a, b) -> {
              boolean aPrefijo = matchesPrefix(a, lowerTerm);
              boolean bPrefijo = matchesPrefix(b, lowerTerm);

              if (aPrefijo && !bPrefijo) return -1;
              if (!aPrefijo && bPrefijo) return 1;

              return a.nombreCompleto().compareToIgnoreCase(b.nombreCompleto());
            })
            .toList();

    int totalElements = ordenados.size();
    int pageSize = Math.max(1, size);
    int currentPage = Math.max(0, page);
    int fromIndex = Math.min(currentPage * pageSize, totalElements);
    int toIndex = Math.min(fromIndex + pageSize, totalElements);

    List<DonanteBusquedaDTO> pagedContent = ordenados.subList(fromIndex, toIndex);
    int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / pageSize);

    return new PageDonantesResponse(
            pagedContent,
            totalElements,
            totalPages,
            currentPage,
            pageSize
    );
  }

  private boolean matchesPrefix(DonanteBusquedaDTO donante, String prefix) {
    boolean nombreCoincide = donante.nombreCompleto() != null
            && donante.nombreCompleto().toLowerCase().startsWith(prefix);
    boolean docCoincide = donante.documento() != null
            && donante.documento().toLowerCase().startsWith(prefix);
    return nombreCoincide || docCoincide;
  }
}