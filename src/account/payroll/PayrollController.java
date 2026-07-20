package account.payroll;

import account.payroll.dto.PayrollRequest;
import account.payroll.dto.PayrollResponse;
import account.security.UserAdapter;
import account.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService service;

    @PostMapping("/api/acct/payments")
    public Map<String, String> upload(@RequestBody @NotEmpty List<@Valid PayrollRequest> payrolls) {
        service.upload(payrolls);
        return Map.of("status", "Added successfully!");
    }

    @PutMapping("/api/acct/payments")
    public Map<String, String> update(@RequestBody @Valid PayrollRequest payroll) {
        service.update(payroll);
        return Map.of("status", "Updated successfully!");
    }

    @GetMapping("/api/empl/payment")
    public ResponseEntity<?> getBy(@RequestParam(required = false) @DateTimeFormat(pattern = "MM-yyyy") YearMonth period, @AuthenticationPrincipal UserAdapter userAdapter) {
        User user = userAdapter.getUser();

        if (period == null) {
            List<PayrollResponse> response = service.findAllByUser(user);
            return ResponseEntity.ok(response);
        }

        PayrollResponse response = service.getByUserAndPeriod(user, period);
        return ResponseEntity.ok(response);
    }
}
