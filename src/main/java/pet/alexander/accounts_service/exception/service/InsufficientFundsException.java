package pet.alexander.accounts_service.exception.service;

import lombok.Getter;

import java.util.UUID;

@Getter
public class InsufficientFundsException  extends RuntimeException {

    private final UUID accountId;

    public InsufficientFundsException(UUID accountId) {
        super();
        this.accountId = accountId;
    }
}