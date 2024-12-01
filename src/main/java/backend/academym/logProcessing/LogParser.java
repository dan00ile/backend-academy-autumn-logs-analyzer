package backend.academym.logProcessing;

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
        "^(?<remoteAddr>\\S+) - (?<remoteUser>\\S+) "
            + "\\[(?<timeLocal>[^]]+)] "
            + "\"(?<request>[^\"\\\\]*(?:\\\\.[^\"\\\\]*)*)\" "
            + "(?<status>\\d{3}) "
            + "(?<bodyBytesSent>\\d+) "
            + "\"(?<httpReferer>[^\"]*)\" "
            + "\"(?<httpUserAgent>[^\"]*)\"$";
    private static final int URL_PARTS_COUNT = 3;

    private static final Pattern PATTERN = Pattern.compile(LOG_ENTRY_PATTERN);
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
        DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);
    private static final Logger LOGGER = Logger.getLogger(LogParser.class.getName());

    public LogRecord parseLogLine(String logLine) {
        if (logLine == null) {
            return null;
        }

        Matcher matcher = PATTERN.matcher(logLine);
        if (!matcher.matches()) {
            LOGGER.warning("Строка не соответствует формату: " + logLine);
            return null;
        }

        LogRecord logRecord = new LogRecord();
        try {
            logRecord.remoteAddr(matcher.group("remoteAddr"));
            logRecord.remoteUser(matcher.group("remoteUser"));

            String timeLocalStr = matcher.group("timeLocal");
            LocalDateTime timeLocal = LocalDateTime.parse(timeLocalStr, DATE_TIME_FORMATTER);
            logRecord.timeLocal(timeLocal);

            String request = matcher.group("request");
            String[] requestParts = request.split(" ");

            if (requestParts.length == URL_PARTS_COUNT) {
                logRecord.requestMethod(requestParts[0]);
                logRecord.requestUri(unescape(requestParts[1]));
                logRecord.requestProtocol(requestParts[2]);
            } else {
                LOGGER.warning("Неверный формат запроса у строки: " + logLine);
                logRecord.requestMethod("-");
                logRecord.requestUri("-");
                logRecord.requestProtocol("-");
            }

            logRecord.status(Integer.parseInt(matcher.group("status")));
            logRecord.bodyBytesSent(Integer.parseInt(matcher.group("bodyBytesSent")));
            logRecord.httpReferer(matcher.group("httpReferer"));
            logRecord.httpUserAgent(matcher.group("httpUserAgent"));
        } catch (Exception e) {
            LOGGER.severe("Ошибка при парсинге строки: " + logLine);
            return null;
        }

        return logRecord;
    }

    private String unescape(String str) {
        return str.replace("\\\"", "\"");
    }
}
