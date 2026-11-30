package ABB.Tech.Class2.test.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AzPhoneNumberValidator implements ConstraintValidator<AzPhoneNumber, String> {

    private static final String AZ_PHONE_NUMBER_REGEX = "^(\\+994|0)(50|51|55|70|77|99|10)\\d{7}$";

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()){
            return false;
        }
        String phoneNumber = value.replace(" ", "");
        return phoneNumber.matches(AZ_PHONE_NUMBER_REGEX);
    }
}
