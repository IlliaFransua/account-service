package account.payroll;

import account.payroll.dto.PayrollRequest;
import account.payroll.dto.PayrollResponse;
import account.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PayrollMapper {

    @Mapping(target = "id", ignore = true)
    Payroll toEntity(PayrollRequest request, User user);

    @Mapping(target = "name", source = "user.name")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "salary", source = "payroll.salaryAsString")
    @Mapping(target = "period", source = "period")
    PayrollResponse toResponse(Payroll payroll, User user, String period);
}
