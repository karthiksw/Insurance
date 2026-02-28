package pl.altkom.asc.lab.micronaut.poc.payment.init;

import org.slf4j.Logger;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.altkom.asc.lab.micronaut.poc.payment.domain.PolicyAccount;
import pl.altkom.asc.lab.micronaut.poc.payment.domain.PolicyAccountRepository;

@Service
public class DataLoader {
    private static final Logger log = org.slf4j.LoggerFactory.getLogger(DataLoader.class);
    private final PolicyAccountRepository policyAccountDb;

    public DataLoader(PolicyAccountRepository policyAccountDb) {
        this.policyAccountDb = policyAccountDb;
    }

    @Transactional
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        DemoAccountsFactory.demoAccounts().forEach(this::addIfNotExists);
        log.info("Demo data added");
    }
    
    private void addIfNotExists(PolicyAccount account) {
        if (!policyAccountDb.findByPolicyAccountNumber(account.getPolicyAccountNumber()).isPresent()) {
            policyAccountDb.save(account);
        }
    }
}
