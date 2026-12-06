package ABB.Tech.Class2.test.exception;

import ABB.Tech.Class2.test.response.ErrorResponse;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(
            MethodArgumentNotValidException e){
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            errors.merge(
                    fieldError.getField() ,
                    fieldError.getDefaultMessage() ,
                    (a , b) -> a + ", " + b
            );
        }
        return new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Validation Failed" ,
                errors ,
                LocalDateTime.now());
    }

    @ExceptionHandler(IllegalTransactionStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleTransactionState(
            IllegalTransactionStateException e
    ){
        return new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                e.getMessage(),
                Map.of(),
                LocalDateTime.now());
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleConcurrency(
            ConcurrencyFailureException e
    ){
        return new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                e.getMessage(),
                Map.of(),
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleIllegalState(IllegalStateException e){
        return new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                e.getMessage(),
                Map.of(),
                LocalDateTime.now()
        );
    }
}
