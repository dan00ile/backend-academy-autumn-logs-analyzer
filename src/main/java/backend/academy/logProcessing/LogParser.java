package backend.academy.logProcessing;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class LogParser {
    private static final String LOG_ENTRY_PATTERN =
        "^(?<remoteAddr>\\S+) - (?<remoteUser>\\S+) " +
            "\\[(?<timeLocal>[^]]+)] " +
            "\"(?<request>[^\"\\\\]*(?:\\\\.[^\"\\\\]*)*)\" " +
            "(?<status>\\d{3}) " +
            "(?<bodyBytesSent>\\d+) " +
            "\"(?<httpReferer>[^\"]*)\" " +
            "\"(?<httpUserAgent>[^\"]*)\"$";

    private static final Pattern PATTERN = Pattern.compile(LOG_ENTRY_PATTERN);
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
        DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);
    private static final Logger LOGGER = Logger.getLogger(LogParser.class.getName());

    public LogRecord parseLogLine(String logLine) {
        if (logLine == null) return null;

        Matcher matcher = PATTERN.matcher(logLine);
        if (!matcher.matches()) {
            LOGGER.warning("Строка не соответствует формату: " + logLine);
            return null;
        }

        LogRecord record = new LogRecord();
        try {
            record.remoteAddr(matcher.group("remoteAddr"));
            record.remoteUser(matcher.group("remoteUser"));

            String timeLocalStr = matcher.group("timeLocal");
            LocalDateTime timeLocal = LocalDateTime.parse(timeLocalStr, DATE_TIME_FORMATTER);
            record.timeLocal(timeLocal);

            String request = matcher.group("request");
            String[] requestParts = request.split(" ");
            if (requestParts.length == 3) {
                record.requestMethod(requestParts[0]);
                record.requestUri(unescape(requestParts[1]));
                record.requestProtocol(requestParts[2]);
            } else {
                LOGGER.warning("Неверный формат запроса у строки: " + logLine);
                record.requestMethod("-");
                record.requestUri("-");
                record.requestProtocol("-");
            }

            record.status(Integer.parseInt(matcher.group("status")));
            record.bodyBytesSent(Integer.parseInt(matcher.group("bodyBytesSent")));
            record.httpReferer(matcher.group("httpReferer"));
            record.httpUserAgent(matcher.group("httpUserAgent"));
        } catch (Exception e) {
            LOGGER.severe("Ошибка при парсинге строки: " + logLine);
            return null;
        }

        return record;
    }

    private String unescape(String str) {
        return str.replace("\\\"", "\"");
    }
}
