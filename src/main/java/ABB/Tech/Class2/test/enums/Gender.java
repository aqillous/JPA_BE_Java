package ABB.Tech.Class2.test.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum Gender {
    MALE(1),
    FEMALE(2);

    private final Integer dbCode;

    Gender(Integer dbCode) {
        this.dbCode = dbCode;
    }

    public static Gender findByDbCode(Integer dbCode) {
        return Arrays.stream(Gender.values())
                .filter(gender -> gender.getDbCode().equals(dbCode))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid dbCode: " + dbCode));
    }
}
