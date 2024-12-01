package backend.academym.logReader;

import backend.academym.logProcessing.LogParser;
import backend.academym.logProcessing.LogRecord;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class FileLogReader implements LogReader {
    private static final Logger LOGGER = Logger.getLogger(FileLogReader.class.getName());
    private final LogParser parser;

    @Override
    public Stream<LogRecord> readLogStream(String path) {
        try {
            String baseDir = path.contains("**") ? path.substring(0, path.indexOf("**"))
                : path.substring(0, path.lastIndexOf("\\") + 1);
            // Почему он тут хочет, чтобы я удалил path.length()..... Он же нужен
            String pattern = path.substring(baseDir.length(), path.length());
            pattern = pattern.replace('\\', '/');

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
                    throw new RuntimeException("Что-то пошло не так при обработке файла(-ов): " + e.getMessage(), e);
                }
            }).onClose(() -> closeSilently(files));
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при обработке пути: " + path, e);
        }
    }

    // При использовании try внутри try, чтобы работал AutoCloseable, происходят ошибки,
    // как это реализовать без доп метода не знаю(
    public void closeSilently(AutoCloseable closeable) {
        try {
            if (closeable != null) {
                closeable.close();
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Что-то пошло не так при закрытии потока: " + e.getMessage(), e);
        }
    }
}
