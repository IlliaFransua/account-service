package account.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PasswordRequest(@JsonProperty("new_password") String newPassword) {
}
