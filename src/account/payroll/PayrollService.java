package account.payroll;

import account.payroll.dto.PayrollRequest;
import account.payroll.dto.PayrollResponse;
import account.user.User;
import account.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PayrollService {

    private final PayrollRepository repository;

    private final PayrollMapper mapper;

    private final UserRepository userRepository;

    @Transactional
    public void upload(List<PayrollRequest> requests) {
        checkNoDuplicatePeriods(requests);

        Set<String> emails = requests.stream()
                .map(PayrollRequest::employee)
                .collect(Collectors.toSet());

        Map<String, User> users = userRepository.findAllByEmailIgnoreCaseIn(emails)
                .stream().collect(Collectors.toMap(User::getEmail, Function.identity()));

        var missing = emails.stream().filter(email -> !users.containsKey(email)).toList();
        if (!missing.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknow employee: " + missing);
        }

        var payrolls = requests.stream()
                .map(payroll ->
                        mapper.toEntity(payroll, users.get(payroll.employee()))).toList();

        repository.saveAll(payrolls);
    }

    @Transactional
    public void update(PayrollRequest request) {
        var payroll = repository.findByUserEmailAndPeriod(request.employee(), request.period()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        payroll.setSalary(request.salary());
    }

    public List<PayrollResponse> findAllByUser(User user) {
        return repository.findAllByUserEmailIgnoreCase(user.getEmail(), Sort.by("period").descending())
                .stream().map(payroll -> new PayrollResponse(user.getName(),
                        user.getLastName(), payroll.getPeriod().format(DateTimeFormatter.ofPattern("MMMM-yyyy", Locale.ENGLISH)), payroll.getSalaryAsString())).toList();
    }

    public PayrollResponse getByUserAndPeriod(User user, YearMonth period) {
        return repository.getByUserEmailIgnoreCaseAndPeriod(user.getEmail(), period)
                .map(payroll -> mapper.toResponse(payroll, user, payroll.getPeriod().format(DateTimeFormatter.ofPattern("MMMM-yyyy", Locale.ENGLISH))))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void checkNoDuplicatePeriods(Collection<PayrollRequest> payrolls) {
        Set<String> seen = new HashSet<>();
        for (var payroll : payrolls) {
            String key = payroll.employee().toLowerCase(Locale.ROOT) + "|" + payroll.period();
            if (!seen.add(key)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate period for employee: " + payroll.employee());
            }
        }
    }
}
