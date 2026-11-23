package pet.alexander.accounts_service.exception.service;

import lombok.Getter;

@Getter
public class EmailAlreadyExistsException extends RuntimeException {

    private final String email;

    public EmailAlreadyExistsException(String email) {
        super();
        this.email = email;
    }

}
