package pet.alexander.accounts_service.exception.service;

import lombok.Getter;

import java.util.UUID;

@Getter
public class AccountAlreadyBlockedException extends RuntimeException {

    private final UUID accountId;

    public AccountAlreadyBlockedException(UUID accountId) {
        super();
        this.accountId = accountId;
    }
}
