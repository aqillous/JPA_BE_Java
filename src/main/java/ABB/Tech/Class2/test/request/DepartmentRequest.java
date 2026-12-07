package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.enums.ValidationMessage;
import ABB.Tech.Class2.test.validation.AzPhoneNumber;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest (

        @NotBlank(message = ValidationMessage.Keys.REQUIRED)
        @Size(max = 50, message = ValidationMessage.Keys.SIZE_MAX)
        String name,

        @Size(max = 150 , message = ValidationMessage.Keys.SIZE_MAX)
        String location,
        @AzPhoneNumber
        String phone
){
}
