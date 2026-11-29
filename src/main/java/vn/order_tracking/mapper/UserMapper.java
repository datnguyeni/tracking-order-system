package vn.order_tracking.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.order_tracking.dto.request.CreateUserRequest;
import vn.order_tracking.dto.response.UserResponse;
import vn.order_tracking.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "email", source = "email")
    @Mapping(target = "username", source = "username")
    @Mapping(target = "fullName", source = "fullName")
    @Mapping(target = "phone", source = "phone")
    User toEntity(CreateUserRequest request);

    UserResponse toResponse(User user);
}
