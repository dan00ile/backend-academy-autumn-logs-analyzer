package backend.academy.logProcessing;

import java.time.LocalDateTime;
import java.util.stream.Stream;

public class LogFilter {
    private final String[] filterFields;
    private final String[] filterValues;
    private final LocalDateTime fromTime;
    private final LocalDateTime toTime;

    public LogFilter(String[] filterFields, String[] filterValues, LocalDateTime fromTime, LocalDateTime toTime) {
        this.filterFields = filterFields;
        this.filterValues = filterValues;
        this.fromTime = fromTime;
        this.toTime = toTime;
        if (filterFields.length != filterValues.length) {
            throw new IllegalArgumentException("Количество полей и значений фильтра не совпадает.");
        }
    }

    public Stream<LogRecord> filter(Stream<LogRecord> logStream) {
        logStream = logStream.filter(record -> isWithinTimeRange(record, fromTime, toTime));

        for (int i = 0; i < filterFields.length; i++) {
            String field = filterFields[i].trim();
            String value = filterValues[i].trim();
            logStream = logStream.filter(record -> {
                String fieldValue = getFieldValue(record, field);
                return fieldValue != null && fieldValue.matches(convertWildcardToRegex(value));
            });
        }

        return logStream;
    }

    private String getFieldValue(LogRecord record, String field) {
        return switch (field.toLowerCase()) {
            case "agent" -> record.httpUserAgent();
            case "method" -> record.requestMethod();
            case "status" -> String.valueOf(record.status());
            default -> null;
        };
    }

    private String convertWildcardToRegex(String wildcard) {
        return wildcard.replace("*", ".*");
    }

    private static boolean isWithinTimeRange(LogRecord record, LocalDateTime from, LocalDateTime to) {
        LocalDateTime time = record.timeLocal();
        return (from == null || !time.isBefore(from)) && (to == null || !time.isAfter(to));
    }
}
