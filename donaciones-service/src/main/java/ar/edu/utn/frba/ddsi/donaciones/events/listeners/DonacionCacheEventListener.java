package ar.edu.utn.frba.ddsi.donaciones.events.listeners;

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
        log.debug("Desalojando cachés tras cambio de estado de donación | donacionId={} caches=stockDonaciones,metricasLanding",
            event.donacionId());
        Cache stockCache = cacheManager.getCache("stockDonaciones");
        if (stockCache != null) stockCache.clear();
        Cache landingCache = cacheManager.getCache("metricasLanding");
        if (landingCache != null) landingCache.clear();
    }
}
