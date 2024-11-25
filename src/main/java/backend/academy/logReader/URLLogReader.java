package backend.academy.logReader;

import backend.academy.LogParser;
import backend.academy.LogRecord;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Objects;
import java.util.stream.Stream;

public class URLLogReader implements LogReader {
    private final LogParser parser;

    public URLLogReader(LogParser parser) {
        this.parser = parser;
    }

    @Override
    public Stream<LogRecord> readLogStream(String path) {
        try {
            URI uri = new URI(path);
            URL url = uri.toURL();
            BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream()));
            return reader.lines()
                .map(parser::parseLogLine)
                .filter(Objects::nonNull);
        } catch (Exception e) {
            throw new RuntimeException("Error reading log from URL: " + path, e);
        }
    }
}
