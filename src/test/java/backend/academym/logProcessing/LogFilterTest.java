package backend.academym.logProcessing;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LogFilterTest {
    LogRecord record1;
    LogRecord record2;
    LogRecord record3;

    @BeforeEach
    public void setUp() {
        record1 = new LogRecord("127.0.0.1", "-",
            LocalDateTime.of(2024, 12, 1, 10, 0),
            "GET", "/index.html", "HTTP/1.1",
            200, 1024, "-", "Mozilla/5.0");
        record2 = new LogRecord("127.0.0.1", "-",
            LocalDateTime.of(2024, 12, 1, 12, 0),
            "POST", "/index.html", "HTTP/1.1",
            404, 1024, "-", "Chrome/91.0");
        record3 = new LogRecord("127.0.0.1", "-",
            LocalDateTime.of(2024, 12, 1, 14, 0),
            "PUT", "/index.html", "HTTP/1.1",
            200, 1024, "-", "Mozilla/5.0");
    }

    @Test
    public void testFilterByTimeRange() {
        LocalDateTime from = LocalDateTime.of(2024, 12, 1, 11, 0);
        LocalDateTime to = LocalDateTime.of(2024, 12, 1, 13, 0);

        LogFilter filter = new LogFilter(new String[] {}, new String[] {}, from, to);

        Stream<LogRecord> logStream = Stream.of(record1, record2, record3);
        Stream<LogRecord> filteredStream = filter.filter(logStream);

        List<LogRecord> filteredLogs = filteredStream.toList();
        assertEquals(1, filteredLogs.size());
        assertEquals(record2, filteredLogs.getFirst());
    }

    @Test
    public void testFilterByFieldsAndValues() {
        String[] filterFields = {"agent", "method"};
        String[] filterValues = {"Mozilla*", "GET"};

        LogFilter filter = new LogFilter(filterFields, filterValues, null, null);

        Stream<LogRecord> logStream = Stream.of(record1, record2, record3);
        Stream<LogRecord> filteredStream = filter.filter(logStream);

        List<LogRecord> filteredLogs = filteredStream.toList();
        assertEquals(1, filteredLogs.size());
        assertEquals(record1, filteredLogs.getFirst());
    }

    @Test
    public void testFilterMultipleFields() {
        String[] filterFields = {"agent", "method"};
        String[] filterValues = {"Mozilla*", "GET"};

        LogFilter filter = new LogFilter(filterFields, filterValues, null, null);

        Stream<LogRecord> logStream = Stream.of(record1, record2, record3);
        Stream<LogRecord> filteredStream = filter.filter(logStream);

        List<LogRecord> filteredLogs = filteredStream.toList();
        assertEquals(1, filteredLogs.size());
        assertEquals(record1, filteredLogs.getFirst());
    }

    @Test
    public void testFilterWithNoMatches() {
        String[] filterFields = {"agent"};
        String[] filterValues = {"Safari*"};

        LogFilter filter = new LogFilter(filterFields, filterValues, null, null);

        Stream<LogRecord> logStream = Stream.of(record1, record2);
        Stream<LogRecord> filteredStream = filter.filter(logStream);

        List<LogRecord> filteredLogs = filteredStream.toList();
        assertTrue(filteredLogs.isEmpty());
    }

    @Test
    public void testFilterWithEmptyFilters() {
        String[] filterFields = {};
        String[] filterValues = {};

        LogFilter filter = new LogFilter(filterFields, filterValues, null, null);

        Stream<LogRecord> logStream = Stream.of(record1, record2);
        Stream<LogRecord> filteredStream = filter.filter(logStream);

        List<LogRecord> filteredLogs = filteredStream.toList();
        assertEquals(2, filteredLogs.size());
    }

    @Test
    public void testFilterWithMismatchedFieldValueCount() {
        String[] filterFields = {"agent"};
        String[] filterValues = {"Mozilla*", "GET"};

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new LogFilter(filterFields, filterValues, null, null);
        });

        assertEquals("Количество полей и значений фильтра не совпадает.", exception.getMessage());
    }
}
