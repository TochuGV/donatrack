package ar.edu.utn.frba.ddsi.donaciones.listeners;

import ar.edu.utn.frba.ddsi.donaciones.events.DonacionEstadoCambiadoEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class DonacionCacheEventListener {

    private final CacheManager cacheManager;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDonacionEstadoCambiado(DonacionEstadoCambiadoEvent event) {
        log.debug("Desalojando caché 'stockDonaciones' tras commit de cambio de estado en donación ID: {}", event.donacionId());
        Cache cache = cacheManager.getCache("stockDonaciones");
        if (cache != null) {
            cache.clear();
        }
    }
}
