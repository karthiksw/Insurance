package pl.altkom.asc.lab.micronaut.poc.pricing.init;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.altkom.asc.lab.micronaut.poc.pricing.domain.Tariffs;

@Component
public class DataLoader {

    private final Tariffs tariffsDb;

    public DataLoader(Tariffs tariffsDb) {
        this.tariffsDb = tariffsDb;
    }

    @Transactional
    @EventListener(ApplicationReadyEvent.class)
    public void loadData() {
        if (!tariffsDb.findByCode("HSI").isPresent()) {
            tariffsDb.save(DemoTariffsFactory.house());
        }
        
        if (!tariffsDb.findByCode("TRI").isPresent()) {
            tariffsDb.save(DemoTariffsFactory.travel());
        }

        if (!tariffsDb.findByCode("FAI").isPresent()) {
            tariffsDb.save(DemoTariffsFactory.farm());
        }

        if (!tariffsDb.findByCode("CAR").isPresent()) {
            tariffsDb.save(DemoTariffsFactory.car());
        }
    }
}
