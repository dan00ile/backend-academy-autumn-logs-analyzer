package backend.academy.logReader;

import backend.academy.InitialValues;
import backend.academy.LogRecord;
import java.util.stream.Stream;

public interface LogReader {
    public Stream<LogRecord> readLogStream(String path);
}
