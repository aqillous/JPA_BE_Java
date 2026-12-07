package ABB.Tech.Class2.test.exception;

import ABB.Tech.Class2.test.enums.ErrorCode;

public class AlreadyExistsException extends BaseException {

    public AlreadyExistsException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }
}
