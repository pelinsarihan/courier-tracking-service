package infrastructure.handler;

import application.shared.exception.ApplicationException;
import domain.shared.exception.DomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final int VALIDATION_ERROR_CODE = 4000;
    private static final int UNREADABLE_REQUEST_ERROR_CODE = 4001;
    private static final int TYPE_MISMATCH_ERROR_CODE = 4002;
    private static final int CONFLICT_ERROR_CODE = 4090;
    private static final int INTERNAL_ERROR_CODE = 5000;

    private final MessageSource messageSource;

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomainException(DomainException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getCode(), resolveMessage(ex.getCode()));
    }

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ErrorResponse> handleApplicationException(ApplicationException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getCode(), resolveMessage(ex.getCode()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, VALIDATION_ERROR_CODE, fieldErrors(ex.getBindingResult()));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBindException(BindException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, VALIDATION_ERROR_CODE, fieldErrors(ex.getBindingResult()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, UNREADABLE_REQUEST_ERROR_CODE,
                resolveMessage(UNREADABLE_REQUEST_ERROR_CODE));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, TYPE_MISMATCH_ERROR_CODE,
                resolveMessage(TYPE_MISMATCH_ERROR_CODE) + ": '" + ex.getName() + "'");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation", ex);
        return buildErrorResponse(HttpStatus.CONFLICT, CONFLICT_ERROR_CODE, resolveMessage(CONFLICT_ERROR_CODE));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Unhandled exception", ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR_CODE,
                resolveMessage(INTERNAL_ERROR_CODE));
    }

    private String fieldErrors(BindingResult bindingResult) {
        String message = bindingResult.getFieldErrors().stream()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return message.isBlank() ? resolveMessage(VALIDATION_ERROR_CODE) : message;
    }

    private String resolveMessage(int code) {
        return messageSource.getMessage(
                String.valueOf(code), null, "Unexpected error", LocaleContextHolder.getLocale());
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, int code, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(code, message, System.currentTimeMillis()));
    }
}
