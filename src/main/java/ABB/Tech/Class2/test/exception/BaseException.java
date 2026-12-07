package ABB.Tech.Class2.test.exception;

import ABB.Tech.Class2.test.enums.ErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Arrays;

@Getter
public abstract class BaseException extends RuntimeException {

    private final ErrorCode errorCode;
    private final Object[] args;

    protected BaseException(ErrorCode errorCode, Object... args) {
        super(errorCode.getCode() + " " + errorCode.getMessageKey());
        this.errorCode = errorCode;
        this.args = Arrays.stream(args).map(String::valueOf).toArray();
    }

    public HttpStatus getHttpStatus() {
        return errorCode.getStatus();
    }

}
