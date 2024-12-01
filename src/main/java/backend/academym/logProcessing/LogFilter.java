package backend.academym.logProcessing;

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
        Stream<LogRecord> filteredStream;
        filteredStream = logStream.filter(logRecord -> isWithinTimeRange(logRecord, fromTime, toTime));

        for (int i = 0; i < filterFields.length; i++) {
            String field = filterFields[i].trim();
            String value = filterValues[i].trim();
            filteredStream = filteredStream.filter(logRecord -> {
                String fieldValue = getFieldValue(logRecord, field);
                return fieldValue != null && fieldValue.matches(convertWildcardToRegex(value));
            });
        }

        return filteredStream;
    }

    private String getFieldValue(LogRecord logRecord, String field) {
        return switch (field.toLowerCase()) {
            case "agent" -> logRecord.httpUserAgent();
            case "method" -> logRecord.requestMethod();
            case "status" -> String.valueOf(logRecord.status());
            default -> null;
        };
    }

    private String convertWildcardToRegex(String wildcard) {
        return wildcard.replace("*", ".*");
    }

    private static boolean isWithinTimeRange(LogRecord logRecord, LocalDateTime from, LocalDateTime to) {
        LocalDateTime time = logRecord.timeLocal();
        return (from == null || !time.isBefore(from)) && (to == null || !time.isAfter(to));
    }
}
