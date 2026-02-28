package pl.altkom.asc.lab.micronaut.poc.payment.infrastructure.adapters.jobs;

import org.slf4j.Logger;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.payment.domain.InPaymentRegistrationService;

import java.time.LocalDate;

@Component
public class BankStatementImportJob {

    private static final Logger log = org.slf4j.LoggerFactory.getLogger(BankStatementImportJob.class);
    private final BankStatementImportJobCfg jobCfg;
    private final InPaymentRegistrationService inPaymentRegistrationService;

    public BankStatementImportJob(BankStatementImportJobCfg jobCfg, InPaymentRegistrationService inPaymentRegistrationService) {
        this.jobCfg = jobCfg;
        this.inPaymentRegistrationService = inPaymentRegistrationService;
    }

    @Scheduled(fixedRate = 28800000) // 8 hours in milliseconds
    public void importBankStatement() {
       log.info("Starting bank statement import job");

       inPaymentRegistrationService.registerInPayments(jobCfg.getImportDir(), LocalDate.now());
    }
}
