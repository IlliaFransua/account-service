package account.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RoleRequest(@NotBlank String user, @NotBlank String role, @NotNull Operation operation) {

    public enum Operation {
        GRANT, REMOVE
    }
}
