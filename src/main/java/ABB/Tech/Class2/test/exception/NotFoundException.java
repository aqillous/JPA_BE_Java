package ABB.Tech.Class2.test.exception;

import ABB.Tech.Class2.test.enums.ErrorCode;

public class NotFoundException extends BaseException {

    public NotFoundException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }
}
