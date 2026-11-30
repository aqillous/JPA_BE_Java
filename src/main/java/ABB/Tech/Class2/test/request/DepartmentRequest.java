package ABB.Tech.Class2.test.request;

import ABB.Tech.Class2.test.validation.AzPhoneNumber;

public record DepartmentRequest (
        String name,
        String location,
        @AzPhoneNumber
        String phone
){
}
