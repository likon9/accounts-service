package pet.alexander.accounts_service.exception.service;

import lombok.Getter;

import java.util.UUID;

@Getter
public class AccountAlreadyClosedException  extends RuntimeException {

    private final UUID accountId;

    public AccountAlreadyClosedException(UUID accountId) {
        super();
        this.accountId = accountId;
    }
}
