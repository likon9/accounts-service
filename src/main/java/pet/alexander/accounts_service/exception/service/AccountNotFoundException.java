package pet.alexander.accounts_service.exception.service;

import lombok.Getter;

import java.util.UUID;

@Getter
public class AccountNotFoundException extends RuntimeException {

    private final UUID accountId;

    public AccountNotFoundException(UUID accountId) {
        super();
        this.accountId = accountId;
    }
}