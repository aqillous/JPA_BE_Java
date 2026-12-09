package ABB.Tech.Class2.test.exception;

import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;
    private final LocaleResolver localeResolver;

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleBase(BaseException ex, HttpServletRequest request) {
        return build(request, ex, ex.getErrorCode(), Map.of(), ex.getArgs());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            String message = fieldError.getDefaultMessage() == null ? "" : fieldError.getDefaultMessage();
            errors.merge(fieldError.getField(), message, (a, b) -> a + ", " + b);
        }
        return build(request, ex, ErrorCode.VALIDATION_ERROR, errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex,
                                                           HttpServletRequest request) {
        return build(request, ex, ErrorCode.MALFORMED_REQUEST, Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                            HttpServletRequest request) {
        return build(request, ex, ErrorCode.TYPE_MISMATCH, Map.of(), ex.getName(), ex.getValue());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.MISSING_PARAMETER, Map.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.METHOD_NOT_SUPPORTED, Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(NoResourceFoundException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.URL_NOT_FOUND, Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.DATA_INTEGRITY_VIOLATION, Map.of());
    }

    @ExceptionHandler(IllegalTransactionStateException.class)
    public ResponseEntity<ErrorResponse> handleTransactionState(IllegalTransactionStateException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.TRANSACTION_STATE_ERROR, Map.of());
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<ErrorResponse> handleConcurrency(ConcurrencyFailureException ex,
                                                           HttpServletRequest request) {
        return build(request, ex, ErrorCode.CONCURRENT_UPDATE, Map.of());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.AUTH_BAD_CREDENTIALS, Map.of());
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse> handleDisabled(DisabledException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.AUTH_ACCOUNT_DISABLED, Map.of());
    }

    @ExceptionHandler(LockedException.class)             // bonus
    public ResponseEntity<ErrorResponse> handleLocked(LockedException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.AUTH_ACCOUNT_LOCKED, Map.of());
    }

    @Component
    public static class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
        private final HandlerExceptionResolver resolver;
        public RestAuthenticationEntryPoint(
                @Qualifier("handlerExceptionResolver")
                HandlerExceptionResolver resolver) {
            this.resolver = resolver;
        }
        @Override
        public void commence(HttpServletRequest request, HttpServletResponse response,
                             AuthenticationException ex) {
            resolver.resolveException(request, response, null,
                    new UnauthorizedException(ErrorCode.AUTH_UNAUTHORIZED));
        }
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.AUTH_ACCESS_DENIED, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        return build(request, ex, ErrorCode.INTERNAL_ERROR, Map.of());
    }

    private ResponseEntity<ErrorResponse> build(HttpServletRequest request, Exception ex,
                                                ErrorCode errorCode, Map<String, String> errors,
                                                Object... args) {
        HttpStatus status = errorCode.getStatus();
        logError(request, ex, errorCode, errors, args);

        String key = errorCode.getMessageKey();
        Locale locale = localeResolver.resolveLocale(request);
        String message = messageSource.getMessage(key, args, key, locale);


        return ResponseEntity.status(status)
                .body(
                        new ErrorResponse(
                                status.value(),
                                errorCode.getCode(),
                                message,
                                errors,
                                MDC.get("traceId"),
                                LocalDateTime.now())
                );
    }

    private void logError(HttpServletRequest request, Exception ex, ErrorCode errorCode,
                          Map<String, String> errors, Object... args) {
        String format = "Request failed: {} {} -> {} {} ({}) [{}] args={} errors={}";
        Object[] values = {
                request.getMethod(), request.getRequestURI(),
                errorCode.getStatus().value(), errorCode.getCode(), errorCode.getMessageKey(),
                ex.getClass().getSimpleName(), Arrays.toString(args), errors
        };
        if (errorCode.getStatus().is5xxServerError()) {
            Object[] withEx = Arrays.copyOf(values, values.length + 1);
            withEx[values.length] = ex;
            log.error(format, withEx);
        } else {
            log.warn(format, values);
        }
    }
}
