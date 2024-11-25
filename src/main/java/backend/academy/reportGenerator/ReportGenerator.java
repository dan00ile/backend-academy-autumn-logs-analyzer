package backend.academy.reportGenerator;

import backend.academy.InitialValues;
import backend.academy.LogReport;
import java.util.stream.Stream;

public interface ReportGenerator {
    public String generateReport(LogReport report, InitialValues metadata);
}
