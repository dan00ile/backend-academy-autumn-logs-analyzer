package backend.academy.logReader;

import backend.academy.logProcessing.LogRecord;
import java.util.stream.Stream;

public interface LogReader {
    Stream<LogRecord> readLogStream(String path);
}
