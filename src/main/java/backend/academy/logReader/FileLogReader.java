package backend.academy.logReader;

import backend.academy.logProcessing.LogParser;
import backend.academy.logProcessing.LogRecord;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class FileLogReader implements LogReader {
    private final LogParser parser;
    private static final String READ_FILE_ERROR_MESSAGE = "Ошибка чтения файла: ";

    @Override
    public Stream<LogRecord> readLogStream(String path) {
        if (!path.contains("*") && !path.contains("?")) {
            List<LogRecord> logRecords;
            Path filePath = Paths.get(path);

            if (!Files.exists(filePath)) {
                System.err.println("Файл не существует: " + filePath);
                return Stream.empty();
            }

            try (Stream<String> lines = Files.lines(filePath)) {
                logRecords = lines.map(parser::parseLogLine)
                    .filter(Objects::nonNull)
                    .toList();
            } catch (IOException e) {
                throw new RuntimeException(READ_FILE_ERROR_MESSAGE + filePath, e);
            }

            return logRecords.stream();
        }

        String baseDir = path.contains("**")
            ? path.substring(0, path.indexOf("**"))
            : path.substring(0, path.lastIndexOf(File.separator) + 1);

        String pattern = path.substring(baseDir.length()).replace('\\', '/');
        Path basePath = Paths.get(baseDir.isEmpty() ? "." : baseDir);
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + pattern);

        List<LogRecord> logRecords = new ArrayList<>();

        try (Stream<Path> files = Files.walk(basePath)
            .filter(Files::isRegularFile)
            .filter(filePath -> {
                try {
                    return matcher.matches(basePath.relativize(filePath.toAbsolutePath()));
                } catch (Exception e) {
                    System.err.println("Ошибка при сопоставлении файла: " + filePath + " - " + e.getMessage());
                    return false;
                }
            })) {

            files.forEach(file -> {
                try (Stream<String> lines = Files.lines(file)) {
                    lines.map(parser::parseLogLine)
                        .filter(Objects::nonNull)
                        .forEach(logRecords::add);
                } catch (IOException e) {
                    throw new RuntimeException(READ_FILE_ERROR_MESSAGE + file, e);
                }
            });
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при обходе файлов: " + pattern + e.getMessage(), e);
        }

        return logRecords.stream();
    }
}
