package application.shared.exception.constant;

public enum ApplicationErrorEnum {

    COURIER_NOT_FOUND_ERROR(2000),
    STORE_NOT_FOUND_ERROR(2001);

    private final int code;

    ApplicationErrorEnum(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
