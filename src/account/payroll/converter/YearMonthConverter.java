package account.payroll.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.YearMonth;

@Converter(autoApply = true)
public class YearMonthConverter implements AttributeConverter<YearMonth, Integer> {

    @Override
    public Integer convertToDatabaseColumn(YearMonth attribute) {
        return attribute == null ? null : attribute.getYear() * 100 + attribute.getMonth().getValue();
    }

    @Override
    public YearMonth convertToEntityAttribute(Integer dbData) {
        return dbData == null ? null : YearMonth.of(dbData / 100, dbData % 100);
    }
}
