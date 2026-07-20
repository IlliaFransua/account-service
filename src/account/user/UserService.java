package account.user;

import account.event.Event;
import account.event.EventService;
import account.user.dto.*;
import account.user.validator.PasswordValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;

    private final PasswordEncoder passwordEncoder;

    private final UserMapper mapper;

    private final PasswordValidator passwordValidator;

    private final EventService eventService;

    @Transactional
    public UserResponse register(UserRequest request) {
        passwordValidator.validatePasswordRules(request.password());
        if (!request.email().endsWith("@acme.com")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User exist!");
        }
        User user = mapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setPayrolls(List.of());
        user.setRoles(List.of(repository.count() == 0 ? User.Role.ADMINISTRATOR : User.Role.USER));
        repository.save(user);
        eventService.log(Event.Action.CREATE_USER, "Anonymous", user.getEmail());
        return mapper.toResponse(user);
    }

    @Transactional
    public void updatePassword(PasswordRequest request, User user) {
        passwordValidator.validateNewPassword(request.newPassword(), user);
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        repository.save(user);
        eventService.log(Event.Action.CHANGE_PASSWORD, user.getEmail(), user.getEmail());
    }

    public List<UserResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public void deleteBy(String email, User user) {
        User targetUser = getByEmailIgnoreCase(email);
        if (targetUser.getRoles().contains(User.Role.ADMINISTRATOR)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Can't remove ADMINISTRATOR role!");
        }
        repository.delete(targetUser);
        String path = ((ServletRequestAttributes) RequestContextHolder
                .currentRequestAttributes()).getRequest().getRequestURI();
        path = path.substring(0, path.length() - 1);
        eventService.log(Event.Action.DELETE_USER, user.getEmail(), targetUser.getEmail(), path);
    }

    @Transactional
    public UserResponse updateRole(RoleRequest request, User user) {
        User.Role targetRole = Arrays.stream(User.Role.values())
                .filter(role -> role.name().equals(request.role()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Role not found!"));

        User targetUser = getByEmailIgnoreCase(request.user());

        if (RoleRequest.Operation.REMOVE == request.operation()) {
            if (!targetUser.getRoles().contains(targetRole)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The user does not have a role!");
            }
            if (User.Role.ADMINISTRATOR == targetRole) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Can't remove ADMINISTRATOR role!");
            }
            if (targetUser.getRoles().size() < 2) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The user must have at least one role!");
            }
            targetUser.getRoles().remove(targetRole);
            String object = "Remove role %s from %s".formatted(targetRole, targetUser.getEmail());
            eventService.log(Event.Action.REMOVE_ROLE, user.getEmail(), object);
        }

        if (RoleRequest.Operation.GRANT == request.operation()) {
            boolean groupConflict = targetUser.getRoles().stream().anyMatch(role -> role.getGroup() != targetRole.getGroup()); // must be in the same group
            if (groupConflict) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The user cannot combine administrative and business roles!");
            }
            targetUser.getRoles().add(targetRole);
            String object = "Grant role %s to %s".formatted(targetRole, targetUser.getEmail());
            eventService.log(Event.Action.GRANT_ROLE, user.getEmail(), object);
        }

        return mapper.toResponse(targetUser);
    }

    private User getByEmailIgnoreCase(String email) {
        return repository.findByEmailIgnoreCase(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!"));
    }

    @Transactional
    public void resetFailedAttempts(String email) {
        repository.findByEmailIgnoreCase(email).ifPresent(user -> {
            if (user.getFailedAttempts() != 0) {
                user.setFailedAttempts(0);
            }
        });
    }

    @Transactional
    public void handleFailedLogin(String email) {
        String path = ((ServletRequestAttributes) RequestContextHolder
                .currentRequestAttributes()).getRequest().getRequestURI();

        repository.findByEmailIgnoreCase(email).ifPresentOrElse(user -> {
            if (!user.isAccountNonLocked()) {
                return;
            }
            eventService.log(Event.Action.LOGIN_FAILED, email, path, path);

            if (user.getRoles().contains(User.Role.ADMINISTRATOR)) {
                return;
            }
            user.incrementFailedAttempts();
            if (user.getFailedAttempts() >= 5) {
                eventService.log(Event.Action.BRUTE_FORCE, user.getEmail(), path, path);
                user.setAccountNonLocked(false);
                eventService.log(Event.Action.LOCK_USER, user.getEmail(), "Lock user " + user.getEmail());
            }
        }, () -> eventService.log(Event.Action.LOGIN_FAILED, email, path, path));
    }

    @Transactional
    public void toggleLock(ToggleLockRequest request, User user) {
        var targetUser = getByEmailIgnoreCase(request.user());

        if (request.operation() == ToggleLockRequest.Operation.LOCK) {
            if (targetUser.getRoles().contains(User.Role.ADMINISTRATOR)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Can't lock the ADMINISTRATOR!");
            }
            targetUser.setAccountNonLocked(false);
            eventService.log(Event.Action.LOCK_USER, targetUser.getEmail(), "Lock user " + targetUser.getEmail());
        }

        if (request.operation() == ToggleLockRequest.Operation.UNLOCK) {
            targetUser.setAccountNonLocked(true);
            targetUser.setFailedAttempts(0);
            eventService.log(Event.Action.UNLOCK_USER, user.getEmail(), "Unlock user " + targetUser.getEmail());
        }
    }
}
