package com.xwyyds.utils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 时间戳转换工具。
 *
 * <p>统一将日期、日期时间、ISO 时间、时间戳转换成毫秒级时间戳。</p>
 */
public final class TimestampUtils {

    /**
     * 没有时区信息的时间字符串，默认按照系统时区解释。
     *
     * <p>如果你的权限系统有固定业务时区，建议改成 ZoneId.of("Asia/Shanghai")。</p>
     */
    private static final ZoneId DEFAULT_ZONE_ID = ZoneId.systemDefault();

    private static final DateTimeFormatter STANDARD_DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private TimestampUtils() {
    }

    /**
     * 将时间字符串转换成毫秒级时间戳。
     *
     * @param text 时间字符串
     * @return 毫秒级时间戳
     */
    public static long convert(String text) {
        return convert(text, DEFAULT_ZONE_ID);
    }

    /**
     * 将时间字符串转换成指定时区下的毫秒级时间戳。
     *
     * @param text 时间字符串
     * @param zoneId 没有时区信息时使用的默认时区
     * @return 毫秒级时间戳
     */
    public static long convert(String text, ZoneId zoneId) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("time text must not be blank");
        }
        if (zoneId == null) {
            throw new IllegalArgumentException("zoneId must not be null");
        }

        String value = normalize(text);

        if (isSecondTimestamp(value)) {
            return Instant.ofEpochSecond(Long.parseLong(value)).toEpochMilli();
        }

        if (isMilliTimestamp(value)) {
            return Long.parseLong(value);
        }

        Long timestamp = tryParseZonedDateTime(value);
        if (timestamp != null) {
            return timestamp;
        }

        timestamp = tryParseOffsetDateTime(value);
        if (timestamp != null) {
            return timestamp;
        }

        timestamp = tryParseInstant(value);
        if (timestamp != null) {
            return timestamp;
        }

        timestamp = tryParseIsoLocalDateTime(value, zoneId);
        if (timestamp != null) {
            return timestamp;
        }

        timestamp = tryParseStandardLocalDateTime(value, zoneId);
        if (timestamp != null) {
            return timestamp;
        }

        timestamp = tryParseLocalDate(value, zoneId);
        if (timestamp != null) {
            return timestamp;
        }

        throw new IllegalArgumentException("Unsupported time format: " + text);
    }

    private static String normalize(String text) {
        String value = text.trim();

        if ((value.startsWith("'") && value.endsWith("'")) ||
                (value.startsWith("\"") && value.endsWith("\""))) {
            return value.substring(1, value.length() - 1).trim();
        }

        return value;
    }

    private static boolean isSecondTimestamp(String value) {
        return value.matches("\\d{10}");
    }

    private static boolean isMilliTimestamp(String value) {
        return value.matches("\\d{13}");
    }

    private static Long tryParseZonedDateTime(String value) {
        try {
            return ZonedDateTime.parse(value).toInstant().toEpochMilli();
        }
        catch (DateTimeParseException ex) {
            return null;
        }
    }

    private static Long tryParseOffsetDateTime(String value) {
        try {
            return OffsetDateTime.parse(value).toInstant().toEpochMilli();
        }
        catch (DateTimeParseException ex) {
            return null;
        }
    }

    private static Long tryParseInstant(String value) {
        try {
            return Instant.parse(value).toEpochMilli();
        }
        catch (DateTimeParseException ex) {
            return null;
        }
    }

    private static Long tryParseIsoLocalDateTime(String value, ZoneId zoneId) {
        try {
            return LocalDateTime.parse(value)
                    .atZone(zoneId)
                    .toInstant()
                    .toEpochMilli();
        }
        catch (DateTimeParseException ex) {
            return null;
        }
    }

    private static Long tryParseStandardLocalDateTime(String value, ZoneId zoneId) {
        try {
            return LocalDateTime.parse(value, STANDARD_DATE_TIME_FORMATTER)
                    .atZone(zoneId)
                    .toInstant()
                    .toEpochMilli();
        }
        catch (DateTimeParseException ex) {
            return null;
        }
    }

    private static Long tryParseLocalDate(String value, ZoneId zoneId) {
        try {
            return LocalDate.parse(value)
                    .atStartOfDay(zoneId)
                    .toInstant()
                    .toEpochMilli();
        }
        catch (DateTimeParseException ex) {
            return null;
        }
    }
}