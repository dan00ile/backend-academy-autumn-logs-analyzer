package backend.academym.logProcessing;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LogStatProcessorTest {
    private final DateTimeFormatter DATE_TIME_FORMATTER =
        DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);
    private LogStatProcessor logStatProcessor;

    @BeforeEach
    public void setUp() {
        logStatProcessor = new LogStatProcessor();
    }

    @Test
    public void testGenerateReport() {
        // Данные для теста
        List<LogRecord> logRecords = List.of(
            new LogRecord("127.0.0.1", "-",
                LocalDateTime.of(2024, 11, 1, 15, 30, 45),
                "GET", "/index.html", "HTTP/1.1",
                200, 1024, "-", "Mozilla/5.0"),
            new LogRecord("127.0.0.1", "-",
                LocalDateTime.of(2024, 11, 1, 15, 31, 45),
                "GET", "/index.html", "HTTP/1.1",
                200, 2048, "-", "Mozilla/5.0"),
            new LogRecord("192.168.0.1", "-",
                LocalDateTime.of(2024, 11, 1, 15, 32, 45),
                "POST", "/api/data", "HTTP/1.1",
                500, 512, "-", "Chrome/89.0"),
            new LogRecord("192.168.0.1", "-",
                LocalDateTime.of(2024, 11, 1, 15, 33, 45),
                "GET", "/index.html", "HTTP/1.1",
                404, 128, "-", "Safari/13.0")
        );

        LogReport report = logStatProcessor.generateReport(logRecords.stream());

        assertEquals(4, report.totalRequests());
        assertEquals(928.0, report.averageResponseSize());

        double percentile95 = report.percentile95ResponseSize();
        assertTrue(percentile95 > 128 && percentile95 < 2048);

        Map<String, Integer> topIPs = report.topIPs();
        assertEquals(2, topIPs.size());
        assertTrue(topIPs.containsKey("127.0.0.1"));
        assertTrue(topIPs.containsKey("192.168.0.1"));

        Map<String, Integer> topUserAgents = report.topUserAgents();
        assertEquals(3, topUserAgents.size());
        assertTrue(topUserAgents.containsKey("Mozilla/5.0"));
        assertTrue(topUserAgents.containsKey("Chrome/89.0"));
        assertTrue(topUserAgents.containsKey("Safari/13.0"));

        Map<String, Integer> topResources = report.topResources();
        assertEquals(2, topResources.size());
        assertTrue(topResources.containsKey("/index.html"));
        assertTrue(topResources.containsKey("/api/data"));

        Map<Integer, Integer> statusCounts = report.statusCounts();
        assertEquals(3, statusCounts.size());
        assertEquals(2, statusCounts.get(200));
        assertEquals(1, statusCounts.get(500));
        assertEquals(1, statusCounts.get(404));
    }

    @Test
    public void testEmptyLogs() {
        LogReport report = logStatProcessor.generateReport(Stream.empty());

        assertEquals(0, report.totalRequests());
        assertEquals(0.0, report.averageResponseSize());
        assertEquals(0.0, report.percentile95ResponseSize());

        assertTrue(report.topIPs().isEmpty());
        assertTrue(report.topUserAgents().isEmpty());
        assertTrue(report.topResources().isEmpty());
        assertTrue(report.statusCounts().isEmpty());
    }

    @Test
    public void testSingleLogEntry() {
        List<LogRecord> logRecords = List.of(
            new LogRecord("127.0.0.1", "-", LocalDateTime.parse("01/Nov/2024:15:30:45 +0300", DATE_TIME_FORMATTER),
                "GET", "/index.html", "HTTP/1.1", 200, 1024, "-", "Mozilla/5.0")
        );

        LogReport report = logStatProcessor.generateReport(logRecords.stream());

        assertEquals(1, report.totalRequests());
        assertEquals(1024, report.averageResponseSize());
        // Я же правильно понимаю, что при вычислении 95-го перцентиля в "онлайне"
        // он вычисляется с некоторой погрешностью?
        assertTrue(Math.abs(1024 - report.percentile95ResponseSize()) / 1024 < 0.05);

        assertEquals(1, report.topIPs().size());
        assertTrue(report.topIPs().containsKey("127.0.0.1"));

        assertEquals(1, report.topUserAgents().size());
        assertTrue(report.topUserAgents().containsKey("Mozilla/5.0"));

        assertEquals(1, report.topResources().size());
        assertTrue(report.topResources().containsKey("/index.html"));

        assertEquals(1, report.statusCounts().get(200));
    }
}
