package ABB.Tech.Class2.test.validation;

import ABB.Tech.Class2.test.enums.ValidationMessage;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AzPhoneNumberValidator.class)
@Target({ElementType.FIELD , ElementType.PARAMETER , ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface AzPhoneNumber {
    String message() default ValidationMessage.Keys.AZ_PHONE;

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
