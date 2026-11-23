package pet.alexander.accounts_service.exception.service;

import lombok.Getter;

import java.util.UUID;

@Getter
public class OperationNotFoundException extends RuntimeException {

    private final UUID transferId;

    public OperationNotFoundException(UUID transferId) {
        super();
        this.transferId = transferId;
    }
}