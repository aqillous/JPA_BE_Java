package ABB.Tech.Class2.test.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AzPhoneNumberValidator.class)
@Target({ElementType.FIELD , ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface AzPhoneNumber {
    String message() default "Invalid phone number";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
