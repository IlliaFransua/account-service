package account.payroll;

import account.payroll.converter.YearMonthConverter;
import account.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.time.YearMonth;

@Entity
@Table(name = "payrolls", uniqueConstraints = {
        @UniqueConstraint(name = "uk_payroll_user_period", columnNames = {"user_id", "period"})
})
@Getter
@Setter
public class Payroll {

    @Id
    @GeneratedValue
    private Long id;

    @NotNull
    @Convert(converter = YearMonthConverter.class)
    @Column(nullable = false)
    private YearMonth period;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Long salary; // in cents

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public String getSalaryAsString() {
        long dollars = salary / 100;
        long cents = salary % 100;
        return "%d dollar(s) %d cent(s)".formatted(dollars, cents);
    }
}
