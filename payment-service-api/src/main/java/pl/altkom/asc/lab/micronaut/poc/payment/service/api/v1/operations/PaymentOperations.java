package pl.altkom.asc.lab.micronaut.poc.payment.service.api.v1.operations;

import pl.altkom.asc.lab.micronaut.poc.payment.service.api.v1.PolicyAccountDto;
import pl.altkom.asc.lab.micronaut.poc.payment.service.api.v1.PolicyAccountBalanceDto;

import java.util.Collection;

public interface PaymentOperations {

    Collection<PolicyAccountDto> accounts();
    
    PolicyAccountBalanceDto accountBalance(String accountNumber);
}
