package application.shared.exception;

import application.shared.exception.constant.ApplicationErrorEnum;

public class ApplicationException extends RuntimeException {

    private final int code;

    public ApplicationException(ApplicationErrorEnum applicationErrorEnum) {
        code = applicationErrorEnum.getCode();
    }

    public int getCode() {
        return code;
    }
}
