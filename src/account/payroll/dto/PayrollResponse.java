package account.payroll.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PayrollResponse(String name, @JsonProperty("lastname") String lastName,
                              String period, String salary) {
}
