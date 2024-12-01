package backend.academym.logReader;

import backend.academym.logProcessing.LogRecord;
import java.util.stream.Stream;

public interface LogReader {
    Stream<LogRecord> readLogStream(String path);
}
