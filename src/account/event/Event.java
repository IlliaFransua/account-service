package account.event;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "events")
@Getter
@Setter
public class Event {

    @Id
    @GeneratedValue
    private Long id;

    @NotNull
    @Column(nullable = false)
    private Date date;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Action action;

    @NotBlank
    @Column(nullable = false)
    private String subject;

    @NotBlank
    @Column(nullable = false)
    private String object;

    @NotBlank
    @Column(nullable = false)
    private String path;

    @Getter
    @RequiredArgsConstructor
    public enum Action {
        CREATE_USER("A user has been successfully registered"),
        CHANGE_PASSWORD("A user has changed the password successfully"),
        ACCESS_DENIED("A user is trying to access a resource without access rights"),
        LOGIN_FAILED("Failed authentication"),
        GRANT_ROLE("A role is granted to a user"),
        REMOVE_ROLE("A role has been revoked"),
        LOCK_USER("The Administrator has locked the user"),
        UNLOCK_USER("The Administrator has unlocked a user"),
        DELETE_USER("The Administrator has deleted a user"),
        BRUTE_FORCE("A user has been blocked on suspicion of a brute force attack");

        private final String description;
    }
}
