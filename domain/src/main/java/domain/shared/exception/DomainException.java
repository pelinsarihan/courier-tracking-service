package domain.shared.exception;

import domain.shared.exception.constant.DomainErrorEnum;

public class DomainException extends RuntimeException {

    private final int code;

    public DomainException(DomainErrorEnum domainErrorEnum) {
        code = domainErrorEnum.getCode();
    }

    public int getCode() {
        return code;
    }
}
