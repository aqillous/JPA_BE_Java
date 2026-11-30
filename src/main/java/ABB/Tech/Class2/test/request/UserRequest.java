package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.enums.Gender;

public record UserRequest(
        String name,
        String surname,
        String email,
        Gender gender
) {
}
