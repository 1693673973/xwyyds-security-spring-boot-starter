package com.xwyyds;

import com.xwyyds.scope.converters.StandardTypeConverter;
import org.junit.jupiter.api.Test;
import org.springframework.core.convert.TypeDescriptor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;

import static org.assertj.core.api.Assertions.assertThat;

public class StandardTypeConverterTests {


    String year = "2025";
    String date = "2025-01-01";
    String dateTime = "2025-01-01 00:00:00";
    String dateTime1 = "2025-01-01 00:00";


    String intStr= Integer.toString(1);
    String longStr = Long.toString(1L);
    String floatStr = Float.toString(3.14F);
    String doubleStr = Double.toString(3.1415926D);

    @Test
    public void dateTime() {
        assertThat(convert(year, Year.class)).isNotNull();
        assertThat(convert(date, LocalDate.class)).isNotNull();
        assertThat(convert(dateTime, LocalDateTime.class)).isNotNull();
        assertThat(convert(dateTime1, LocalDateTime.class)).isNotNull();
    }

    @Test
    void number(){
        assertThat(convert(intStr, Integer.class)).isNotNull();
        assertThat(convert(longStr, Long.class)).isNotNull();
        assertThat(convert(floatStr, Float.class)).isNotNull();
        assertThat(convert(doubleStr, Double.class)).isNotNull();
    }

    @SuppressWarnings("unchecked")
    private <T> T convert(Object current, Class<T> targetType) {
        StandardTypeConverter converter = new StandardTypeConverter();
        TypeDescriptor sourceTypeDescription = TypeDescriptor.valueOf(current.getClass());
        TypeDescriptor targetTypeDescription = TypeDescriptor.valueOf(targetType);

        if (converter.canConvert(sourceTypeDescription, targetTypeDescription)) {
            Object converted = converter.convert(current, sourceTypeDescription, targetTypeDescription);
            return (T) converted;
        }
        throw new RuntimeException();
    }
}
