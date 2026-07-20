package account.security;

import account.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthenticationEvents {

    private final UserService userService;

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent success) {
        String email = success.getAuthentication().getName();
        userService.resetFailedAttempts(email);
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent failures) {
        String email = failures.getAuthentication().getName();
        userService.handleFailedLogin(email);
    }
}
