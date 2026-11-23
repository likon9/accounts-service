package pet.alexander.accounts_service.exception.service;

import lombok.Getter;

import java.util.UUID;

@Getter
public class AccountBalanceNotZeroException  extends RuntimeException {

    private final UUID accountId;

    public AccountBalanceNotZeroException(UUID accountId) {
        super();
        this.accountId = accountId;
    }
}
