// domain/ports/AccountBalanceRepositoryPort.java
package br.com.itau.challenge.hello.port;

import br.com.itau.challenge.hello.domain.model.AccountBalance;

import java.util.Optional;

public interface AccountBalanceRepositoryPort {
    void save(AccountBalance accountBalance);
    Optional<AccountBalance> findById(String accountId);
}