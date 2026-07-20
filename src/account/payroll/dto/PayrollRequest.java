package account.payroll.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.YearMonth;

public record PayrollRequest(@NotBlank String employee,
                             @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "MM-yyyy") @NotNull YearMonth period,
                             @NotNull @PositiveOrZero Long salary) {
}
