package account.user;

import account.payroll.Payroll;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue
    private Long id;

    @Email
    @NotBlank
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Column(nullable = false)
    private String lastName;

    @NotBlank
    @Column(nullable = false)
    private String password;

    @NotEmpty
    @ElementCollection(fetch = FetchType.EAGER)
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private List<Role> roles;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Payroll> payrolls;

    private int failedAttempts;

    private boolean accountNonLocked = true;

    public void incrementFailedAttempts() {
        ++failedAttempts;
    }

    @Getter
    @RequiredArgsConstructor
    public enum Role {
        USER(Group.BUSINESS), ACCOUNTANT(Group.BUSINESS), ADMINISTRATOR(Group.ADMIN), AUDITOR(Group.BUSINESS);

        private final Group group;

        public enum Group {
            ADMIN, BUSINESS
        }
    }
}
