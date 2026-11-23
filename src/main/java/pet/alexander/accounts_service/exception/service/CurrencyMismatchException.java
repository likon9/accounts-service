package pet.alexander.accounts_service.exception.service;

import lombok.Getter;

import java.util.UUID;

@Getter
public class CurrencyMismatchException  extends RuntimeException {

    private final UUID accountId;

    public CurrencyMismatchException(UUID accountId) {
        super();
        this.accountId = accountId;
    }
}
