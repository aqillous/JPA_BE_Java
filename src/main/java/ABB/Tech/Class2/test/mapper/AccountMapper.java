package ABB.Tech.Class2.test.mapper;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.response.AccountResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    AccountResponse toResponse(Account account);

}
