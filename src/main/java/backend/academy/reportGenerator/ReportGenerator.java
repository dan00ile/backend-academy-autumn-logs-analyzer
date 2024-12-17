package backend.academy.reportGenerator;

import backend.academy.logProcessing.InitialValues;
import backend.academy.logProcessing.LogReport;

public interface ReportGenerator {
    String generateReport(LogReport report, InitialValues metadata);
}
