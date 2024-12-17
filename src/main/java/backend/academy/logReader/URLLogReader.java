package backend.academy.logReader;

import backend.academy.logProcessing.LogParser;
import backend.academy.logProcessing.LogRecord;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.util.Objects;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class URLLogReader implements LogReader {
    private final LogParser parser;

    @Override
    public Stream<LogRecord> readLogStream(String path) {
        try {
            URI uri = new URI(path);
            URL url = uri.toURL();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream()))) {
                return reader.lines()
                    .map(parser::parseLogLine)
                    .filter(Objects::nonNull);
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка чтения лога через URL: " + path, e);
        }
    }
}
