package ABB.Tech.Class2.test.mapper;

import ABB.Tech.Class2.test.entity.Passport;
import ABB.Tech.Class2.test.request.PassportRequest;
import ABB.Tech.Class2.test.response.PassportResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PassportMapper {

    @Mapping(target = "id" , ignore = true)
    @Mapping(target = "user" , ignore = true)
    Passport toEntity(PassportRequest request);

    @Mapping(target = "userId" , source = "user.id")
    PassportResponse toResponse(Passport passport);
}
