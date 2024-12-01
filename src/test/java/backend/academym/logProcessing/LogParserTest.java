package backend.academym.logProcessing;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class LogParserTest {
    private LogParser logParser;

    @BeforeEach
    public void setUp() {
        logParser = new LogParser();
    }

    @Test
    public void testValidLogLine() {
        String logLine =
            "127.0.0.1 - user [01/Nov/2024:15:30:45 +0300] \"GET /index.html HTTP/1.1\" 200 1234 \"-\" \"Mozilla/5.0\"";

        LogRecord logRecord = logParser.parseLogLine(logLine);

        assertNotNull(logRecord);
        assertEquals("127.0.0.1", logRecord.remoteAddr());
        assertEquals("user", logRecord.remoteUser());
        assertEquals(LocalDateTime.of(2024, 11, 1, 15, 30, 45, 0)
            , logRecord.timeLocal());
        assertEquals("GET", logRecord.requestMethod());
        assertEquals("/index.html", logRecord.requestUri());
        assertEquals("HTTP/1.1", logRecord.requestProtocol());
        assertEquals(200, logRecord.status());
        assertEquals(1234, logRecord.bodyBytesSent());
        assertEquals("-", logRecord.httpReferer());
        assertEquals("Mozilla/5.0", logRecord.httpUserAgent());
    }

    @Test
    public void testLogLineWithInvalidFormat() {
        String logLine = "127.0.0.1 - user [01/Nov/2024:15:30:45 +0300] \"GET /index.html\" 200 1234";

        LogRecord logRecord = logParser.parseLogLine(logLine);

        assertNull(logRecord);
    }

    @Test
    public void testLogLineWithMissingParts() {
        String logLine = "127.0.0.1 - user [01/Nov/2024:15:30:45 +0300] \"GET /index.html HTTP/1.1\" 200 1234 \"-\"";
        LogRecord logRecord = logParser.parseLogLine(logLine);

        assertNull(logRecord);
    }

    @Test
    public void testLogLineWithMalformedDate() {
        String logLine = "127.0.0.1 - user [InvalidDate] \"GET /index.html HTTP/1.1\" 200 1234 \"-\" \"Mozilla/5.0\"";

        LogRecord logRecord = logParser.parseLogLine(logLine);

        assertNull(logRecord);
    }

    @Test
    public void testLogLineWithInvalidStatusCode() {
        String logLine =
            "127.0.0.1 - user [01/Nov/2024:15:30:45 +0300] \"GET /index.html HTTP/1.1\" abc 1234 \"-\" \"Mozilla/5.0\"";

        LogRecord logRecord = logParser.parseLogLine(logLine);

        assertNull(logRecord);
    }

    @Test
    public void testLogLineWithInvalidRequestMethod() {
        String logLine =
            "127.0.0.1 - user [01/Nov/2024:15:30:45 +0300] \"INVALID /index.html HTTP/1.1\" 200 1234 \"-\" \"Mozilla/5.0\"";

        LogRecord logRecord = logParser.parseLogLine(logLine);

        assertNotNull(logRecord);
        assertEquals("INVALID", logRecord.requestMethod());
        assertEquals("/index.html", logRecord.requestUri());
        assertEquals("HTTP/1.1", logRecord.requestProtocol());
    }

    @Test
    public void testLogLineWithEscapedCharactersInRequest() {
        String logLine =
            "127.0.0.1 - user [01/Nov/2024:15:30:45 +0300] \"GET /path/to/file\\\" HTTP/1.1\" 200 1234 \"-\" \"Mozilla/5.0\"";

        LogRecord logRecord = logParser.parseLogLine(logLine);

        assertNotNull(logRecord);
        assertEquals("GET", logRecord.requestMethod());
        assertEquals("/path/to/file\"", logRecord.requestUri());
        assertEquals("HTTP/1.1", logRecord.requestProtocol());
    }

    @Test
    public void testNullLogLine() {
        LogRecord logRecord = logParser.parseLogLine(null);
        assertNull(logRecord);
    }

    @Test
    public void testEmptyLogLine() {
        String logLine = "";
        LogRecord logRecord = logParser.parseLogLine(logLine);
        assertNull(logRecord);
    }
}
