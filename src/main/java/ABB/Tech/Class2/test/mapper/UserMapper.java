package ABB.Tech.Class2.test.mapper;

import ABB.Tech.Class2.test.entity.User;
import ABB.Tech.Class2.test.request.UserRequest;
import ABB.Tech.Class2.test.response.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING , uses = PassportMapper.class)
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passport" , ignore = true)
    User toEntity(UserRequest request);

    UserResponse toResponse(User user);

    List<UserResponse> toResponseList(List<User> users);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passport", ignore = true)
    void updateEntity(UserRequest request, @MappingTarget User user);
}
