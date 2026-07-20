package account.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record UserResponse(Long id, String name, @JsonProperty("lastname") String lastName,
                           String email, @JsonProperty("roles") List<String> authorities) {
}
