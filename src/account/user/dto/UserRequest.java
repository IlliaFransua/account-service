package account.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserRequest(@NotBlank String name, @JsonProperty("lastname") @NotBlank String lastName,
                          @Email @NotBlank String email, @NotBlank String password) {
}
