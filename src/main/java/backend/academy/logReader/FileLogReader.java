package backend.academy.logReader;

import backend.academy.LogParser;
import backend.academy.LogRecord;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.stream.Stream;

public class FileLogReader implements LogReader {
    private final LogParser parser;

    public FileLogReader(LogParser parser) {
        this.parser = parser;
    }

    @Override
    public Stream<LogRecord> readLogStream(String path) {
        try {
            String baseDir = path.contains("**") ? path.substring(0, path.indexOf("**")) : path.substring(0, path.lastIndexOf("\\") + 1);
            String pattern = path.substring(baseDir.length(), path.length());
            pattern = pattern.replace('\\','/');

            Path basePath = Paths.get(baseDir.isEmpty() ? "." : baseDir);
            PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + pattern);

            Stream<Path> files = Files.walk(basePath)
                .filter(Files::isRegularFile)
                .filter(filePath -> matcher.matches(Paths.get(baseDir).relativize(filePath)));

            return files.flatMap(file -> {
                try {
                    Stream<String> lines = Files.lines(file);
                    return lines.map(parser::parseLogLine)
                        .filter(Objects::nonNull)
                        .onClose(() -> closeSilently(lines));
                } catch (IOException e) {
                    System.err.println("Что-то пошло не так при обработке файла(-ов): " + e.getMessage());
                    return Stream.empty();
                }
            }).onClose(() -> closeSilently(files));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void closeSilently(AutoCloseable closeable) {
        try {
            if (closeable != null) {
                closeable.close();
            }
        } catch (Exception e) {
            System.err.println("Что-то пошло не так при закрытии потока: " + e.getMessage());
        }
    }
}
