package backend.academy.logReader;

import backend.academy.logProcessing.LogParser;
import backend.academy.logProcessing.LogRecord;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class FileLogReaderTest {
    private static final String TEST_LOG = "80.91.33.133 - - [17/May/2015:08:05:01 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3 (0.8.16~exp12ubuntu10.17)\"";
    private FileLogReader logReader;
    private static Path logsDir;

    @TempDir static Path tempDir;

    @BeforeEach
    void setUp() {
        logReader = new FileLogReader(new LogParser());
    }

    @SneakyThrows
    @BeforeAll
    static void setUpClass() {
        logsDir = tempDir.resolve("logs");
        Files.createDirectories(logsDir.resolve("one"));
        Files.createDirectories(logsDir.resolve("two"));
        Files.createDirectories(logsDir.resolve("three"));

        Files.writeString(logsDir.resolve("one").resolve("logfile.txt"), TEST_LOG);
        Files.writeString(logsDir.resolve("two").resolve("logfile.txt"), TEST_LOG);
        Files.writeString(logsDir.resolve("three").resolve("logfile.txt"), TEST_LOG);
    }

    @Test
    void testReadLogStream_withGlobPattern() {
        String globPattern = logsDir.toString() + "/**/logfile.txt";

        try (Stream<LogRecord> resultStream = logReader.readLogStream(globPattern)) {
            long count = resultStream.count();
            assertEquals(3, count, "Должно быть прочитано 3 записи логов");
        }
    }

    // Директории создаются нормально, даже первый тест проходить, всё вроде хорошо, но при билде опять проблема....
    @Test
    void testReadLogStream_withoutGlobPattern() {
        String specificPath = logsDir.toString() + "/one/logfile.txt";

        try (Stream<LogRecord> resultStream = logReader.readLogStream(specificPath)) {
            long count = resultStream.count();
            assertEquals(1, count, "Должна быть прочитана 1 запись лога");
        }
    }

    @Test
    void testReadLogStream_noMatchingFiles() {
        Path nonExistentLogFile = logsDir.resolve("one").resolve("logfile1.txt");
        String nonExistentPath = nonExistentLogFile.toString();

        try (Stream<LogRecord> resultStream = logReader.readLogStream(nonExistentPath)) {
            long count = resultStream.count();
            assertEquals(0, count, "Не должно быть прочитано записей логов");
        }
    }
}
