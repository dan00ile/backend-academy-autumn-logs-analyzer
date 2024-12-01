package backend.academym.reportGenerator;

import backend.academym.logProcessing.InitialValues;
import backend.academym.logProcessing.LogReport;

public interface ReportGenerator {
    String generateReport(LogReport report, InitialValues metadata);
}
