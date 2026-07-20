package account.user;

import account.user.dto.UserRequest;
import account.user.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.Locale;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", source = "email", qualifiedByName = "toLower")
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "payrolls", ignore = true)
    @Mapping(target = "roles", ignore = true)
    User toEntity(UserRequest request);

    @Mapping(target = "authorities", source = "roles", qualifiedByName = "toAuthorities")
    UserResponse toResponse(User user);

    @Named("toLower")
    default String toLower(String string) {
        return string == null ? null : string.toLowerCase(Locale.ROOT);
    }

    @Named("toAuthorities")
    default List<String> toAuthorities(List<User.Role> roles) {
        return roles.stream().map(role -> "ROLE_" + role.name()).sorted().toList();
    }
}
