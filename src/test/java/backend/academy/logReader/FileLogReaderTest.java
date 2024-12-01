package backend.academy.logReader;

import backend.academy.logProcessing.LogParser;
import backend.academy.logProcessing.LogRecord;
import backend.academy.logReader.FileLogReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.stream.Stream;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class FileLogReaderTest {

    @Mock
    private LogParser mockParser;

    private FileLogReader fileLogReader;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        fileLogReader = new FileLogReader(mockParser);
    }

    @Test
    public void testReadLogStream_success() throws IOException {
        Path file1 = mock(Path.class);
        Path file2 = mock(Path.class);

        Stream<String> lines1 = Stream.of("127.0.0.1 - - [01/Nov/2024:15:30:45 +0300] \"GET /index.html HTTP/1.1\" 200 1024 \"-\" \"Mozilla/5.0\"");
        Stream<String> lines2 = Stream.of("192.168.0.1 - - [01/Nov/2024:15:31:45 +0300] \"POST /api/data HTTP/1.1\" 500 512 \"-\" \"Chrome/89.0\"");

        when(Files.lines(file1)).thenReturn(lines1);
        when(Files.lines(file2)).thenReturn(lines2);

        LogRecord logRecord1 = mock(LogRecord.class);
        LogRecord logRecord2 = mock(LogRecord.class);

        when(mockParser.parseLogLine(anyString())).thenReturn(logRecord1, logRecord2);

        Stream<Path> pathStream = Stream.of(file1, file2);
        when(Files.walk(ArgumentMatchers.any())).thenReturn(pathStream);

        Stream<LogRecord> result = fileLogReader.readLogStream("test/logs/**");

        assertNotNull(result);
        assertEquals(2, result.count());

        verify(mockParser, times(2)).parseLogLine(anyString());
    }

    @Test
    public void testReadLogStream_empty() throws IOException {
        // Подготовим моки для файловой системы
        Path file = mock(Path.class);
        Stream<String> lines = Stream.empty();

        when(Files.lines(file)).thenReturn(lines);

        // Мокируем результат Files.walk()
        Stream<Path> pathStream = Stream.of(file);
        when(Files.walk(ArgumentMatchers.any())).thenReturn(pathStream);

        // Выполним тестируемый метод
        Stream<LogRecord> result = fileLogReader.readLogStream("test/logs/**");

        // Проверки
        assertNotNull(result);
        assertEquals(0, result.count());  // Нет лог-записей
    }

    @Test
    public void testReadLogStream_fileNotFound() throws IOException {
        when(Files.walk(ArgumentMatchers.any())).thenThrow(new RuntimeException("Ошибка при обходе файлов"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            fileLogReader.readLogStream("test/logs/**");
        });

        assertTrue(exception.getMessage().contains("Ошибка при обходе файлов"));
    }

    @Test
    public void testReadLogStream_parseError() throws IOException {
        // Подготовим моки для файловой системы
        Path file = mock(Path.class);
        Stream<String> lines = Stream.of("invalid log line");

        when(Files.lines(file)).thenReturn(lines);

        // Мокируем результат Files.walk()
        Stream<Path> pathStream = Stream.of(file);
        when(Files.walk(ArgumentMatchers.any())).thenReturn(pathStream);

        // Мокируем парсер, чтобы он возвращал null в случае ошибки
        when(mockParser.parseLogLine(anyString())).thenReturn(null);

        // Выполним тестируемый метод
        Stream<LogRecord> result = fileLogReader.readLogStream("test/logs/**");

        // Проверки
        assertNotNull(result);
        assertEquals(0, result.count());  // Лог-записи не было (парсер вернул null)
    }
}
