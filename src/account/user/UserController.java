package account.user;

import account.security.UserAdapter;
import account.user.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    @PostMapping("/api/auth/signup")
    public UserResponse register(@RequestBody @Valid UserRequest request) {
        return service.register(request);
    }

    @PostMapping("/api/auth/changepass")
    public PasswordResponse updatePassword(@RequestBody @Valid PasswordRequest request, @AuthenticationPrincipal UserAdapter userAdapter) {
        User user = userAdapter.getUser();
        service.updatePassword(request, user);
        return new PasswordResponse(user.getEmail(), "The password has been updated successfully");
    }

    @GetMapping("/api/admin/user/")
    public List<UserResponse> findAll() {
        return service.findAll();
    }

    @DeleteMapping("/api/admin/user/{email}")
    public Map<String, String> deleteBy(@PathVariable String email, @AuthenticationPrincipal UserAdapter userAdapter) {
        service.deleteBy(email, userAdapter.getUser());
        return Map.of("user", email, "status", "Deleted successfully!");
    }

    @PutMapping("/api/admin/user/role")
    public UserResponse updateRole(@RequestBody @Valid RoleRequest request, @AuthenticationPrincipal UserAdapter userAdapter) {
        return service.updateRole(request, userAdapter.getUser());
    }

    @PutMapping("/api/admin/user/access")
    public Map<String, String> toggleLock(@RequestBody @Valid ToggleLockRequest request, @AuthenticationPrincipal UserAdapter userAdapter) {
        service.toggleLock(request, userAdapter.getUser());
        String operation = request.operation() == ToggleLockRequest.Operation.LOCK ? "locked" : "unlocked";
        return Map.of("status", "User %s %s!".formatted(request.user().toLowerCase(Locale.ROOT), operation));
    }
}
