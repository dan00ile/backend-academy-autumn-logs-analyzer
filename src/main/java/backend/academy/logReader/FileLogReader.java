package backend.academy.logReader;

import backend.academy.logProcessing.LogParser;
import backend.academy.logProcessing.LogRecord;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class FileLogReader implements LogReader {
    private static final Logger LOGGER = Logger.getLogger(FileLogReader.class.getName());
    private final LogParser parser;

    @Override
    public Stream<LogRecord> readLogStream(String path) {
        String baseDir = path.contains("**")
            ? path.substring(0, path.indexOf("**"))
            : path.substring(0, path.lastIndexOf("\\") + 1);

        String pattern = path.substring(baseDir.length()).replace('\\', '/');

        Path basePath = Paths.get(baseDir.isEmpty() ? "." : baseDir);
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + pattern);

        List<LogRecord> logRecords = new ArrayList<>();

        try (Stream<Path> files = Files.walk(basePath)
            .filter(Files::isRegularFile)
            .filter(filePath -> matcher.matches(basePath.relativize(filePath)))) {

            files.forEach(file -> {
                try (Stream<String> lines = Files.lines(file)) {
                    lines.map(parser::parseLogLine)
                        .filter(Objects::nonNull)
                        .forEach(logRecords::add);
                } catch (IOException e) {
                    throw new RuntimeException("Ошибка при чтении файла: " + file, e);
                }
            });

        } catch (IOException e) {
            throw new RuntimeException("Ошибка при обходе файлов: " + path + e.getMessage(), e);
        }

        return logRecords.stream();
    }
}
