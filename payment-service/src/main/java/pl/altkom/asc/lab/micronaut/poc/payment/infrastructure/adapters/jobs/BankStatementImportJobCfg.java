package pl.altkom.asc.lab.micronaut.poc.payment.infrastructure.adapters.jobs;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "payments")
class BankStatementImportJobCfg {
    private String importDir = "./bank_imports";

    public String getImportDir() {
        return this.importDir;
    }

    public void setImportDir(String importDir) {
        this.importDir = importDir;
    }
}
