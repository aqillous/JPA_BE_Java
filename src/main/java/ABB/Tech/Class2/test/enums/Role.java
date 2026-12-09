package ABB.Tech.Class2.test.enums;

import ABB.Tech.Class2.test.exception.BusinessException;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum Role {
    ADMIN(1),
    MANAGER(2),
    USER(3);

    private final Integer dbCode;

    Role(Integer dbCode) {
        this.dbCode = dbCode;
    }

    public static Role findByDbCode(Integer dbCode) {
        return Arrays.stream(Role.values())
                .filter(role -> role.getDbCode().equals(dbCode))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_ERROR ,dbCode));
    }

    public String authority() {
        return "ROLE_" + name();
    }
}

