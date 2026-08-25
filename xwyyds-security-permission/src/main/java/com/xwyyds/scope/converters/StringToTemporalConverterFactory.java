package com.xwyyds.scope.converters;

import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.Temporal;
import java.util.List;

class StringToTemporalConverterFactory implements ConverterFactory<String, Temporal> {

    static final List<DateTimeFormatter> DATE_TIME_FORMATTERS = List.of(
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    );

    static final List<DateTimeFormatter> DATE_FORMATTERS = List.of(
            DateTimeFormatter.ISO_LOCAL_DATE
    );

    @Override
    public <T extends Temporal> Converter<String, T> getConverter(Class<T> targetType) {
        return new StringToTemporalConverter<>(targetType);
    }

    private static class StringToTemporalConverter<T extends Temporal> implements Converter<String, T> {

        private final Class<T> targetType;

        public StringToTemporalConverter(Class<T> targetType) {
            this.targetType = targetType;
        }

        @Override
        @SuppressWarnings("unchecked")
        public @Nullable T convert(String source) {
            if (source.isEmpty()) {
                return null;
            }
            Class<T> targetClazz = this.targetType;
            if (targetClazz == Year.class) {
                return (T) Year.parse(source);
            }
            else if (targetClazz == LocalDate.class) {
                for (DateTimeFormatter formatter : DATE_FORMATTERS) {
                    try {
                        return (T) LocalDate.parse(source, formatter);
                    } catch (DateTimeParseException e) {
                        //继续下一个
                    }
                }
            }
            else if (targetClazz == LocalDateTime.class) {
                for (DateTimeFormatter formatter : DATE_TIME_FORMATTERS) {
                    try {
                        return (T) LocalDateTime.parse(source, formatter);
                    } catch (DateTimeParseException e) {
                        //继续下一个
                    }
                }
            }
            throw new IllegalArgumentException("不支持的目标日期时间类型！");
        }
    }
}
