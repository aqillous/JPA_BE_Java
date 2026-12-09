package ABB.Tech.Class2.test.exception;

import ABB.Tech.Class2.test.enums.ErrorCode;

public class UnauthorizedException extends BaseException {
    public UnauthorizedException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }
}
