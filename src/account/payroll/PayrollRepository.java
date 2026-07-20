package account.payroll;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    Optional<Payroll> findByUserEmailAndPeriod(String email, YearMonth period);

    List<Payroll> findAllByUserEmailIgnoreCase(String email, Sort date);

    Optional<Payroll> getByUserEmailIgnoreCaseAndPeriod(String email, YearMonth period);
}
