package backend.academym.reportGenerator;

import backend.academym.logProcessing.InitialValues;
import backend.academym.logProcessing.LogReport;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsciiDocReportGenTest {
    @InjectMocks
    private AsciiDocReportGen reportGen;

    @Mock
    private LogReport logReport;

    @Mock
    private InitialValues metadata;

    private final DateTimeFormatter DATE_TIME_FORMATTER =
        DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    @Test
    void testGenerateReport() {
        when(metadata.fileName()).thenReturn("logfile.log");
        when(metadata.startDate()).
            thenReturn(LocalDateTime.parse("01/Jan/2023:15:30:45 +0300", DATE_TIME_FORMATTER));
        when(metadata.endDate()).
            thenReturn(LocalDateTime.parse("01/Dec/2023:15:30:45 +0300", DATE_TIME_FORMATTER));

        when(logReport.totalRequests()).thenReturn(1000);
        when(logReport.averageResponseSize()).thenReturn(250.5);
        when(logReport.percentile95ResponseSize()).thenReturn(500.2);

        Map<String, Integer> topResources = new HashMap<>();
        topResources.put("/index.html", 150);
        topResources.put("/about.html", 100);
        when(logReport.topResources()).thenReturn(topResources);

        Map<Integer, Integer> statusCounts = new HashMap<>();
        statusCounts.put(200, 800);
        statusCounts.put(404, 100);
        when(logReport.statusCounts()).thenReturn(statusCounts);

        Map<String, Integer> topIPs = new HashMap<>();
        topIPs.put("192.168.1.1", 300);
        topIPs.put("192.168.1.2", 250);
        when(logReport.topIPs()).thenReturn(topIPs);

        Map<String, Integer> topUserAgents = new HashMap<>();
        topUserAgents.put("Mozilla/5.0", 500);
        topUserAgents.put("Chrome/91.0", 300);
        when(logReport.topUserAgents()).thenReturn(topUserAgents);


        String result = reportGen.generateReport(logReport, metadata);

        assertNotNull(result);
        assertTrue(result.contains("Общая информация"));
        assertTrue(result.contains("Файл(-ы)"));
        assertTrue(result.contains("logfile.log"));
        assertTrue(result.contains("Начальная дата"));
        assertTrue(result.contains("01.01.2023"));
        assertTrue(result.contains("Конечная дата"));
        assertTrue(result.contains("01.12.2023"));
        assertTrue(result.contains("Количество запросов"));
        assertTrue(result.contains("1000"));
        assertTrue(result.contains("Средний размер ответа"));
        assertTrue(result.contains("250,50") || result.contains("250,5") || result.contains("250.5"));
        assertTrue(result.contains("95-й перцентиль"));
        assertTrue(result.contains("500,20") || result.contains("500,2") || result.contains("500.2"));
        assertTrue(result.contains("Наиболее запрашиваемые ресурсы"));
        assertTrue(result.contains("Ресурс"));
        assertTrue(result.contains("/index.html"));
        assertTrue(result.contains("Количество"));
        assertTrue(result.contains("150"));
        assertTrue(result.contains("Коды ответов"));
        assertTrue(result.contains("200"));
        assertTrue(result.contains("800"));
        assertTrue(result.contains("404"));
        assertTrue(result.contains("100"));
        assertTrue(result.contains("IP-адрес"));
        assertTrue(result.contains("192.168.1.1"));
        assertTrue(result.contains("Топ-3 HTTP User-Agent"));
        assertTrue(result.contains("Mozilla/5.0"));
        assertTrue(result.contains("500"));
    }

    @Test
    void testGenerateReportWithEmptyData() {
        when(metadata.fileName()).thenReturn("logfile.log");
        when(metadata.startDate()).thenReturn(null);
        when(metadata.endDate()).thenReturn(null);

        when(logReport.totalRequests()).thenReturn(0);
        when(logReport.averageResponseSize()).thenReturn(0.0);
        when(logReport.percentile95ResponseSize()).thenReturn(0.0);

        when(logReport.topResources()).thenReturn(new HashMap<>());
        when(logReport.statusCounts()).thenReturn(new HashMap<>());
        when(logReport.topIPs()).thenReturn(new HashMap<>());
        when(logReport.topUserAgents()).thenReturn(new HashMap<>());

        String result = reportGen.generateReport(logReport, metadata);

        assertTrue(result.contains("Файл(-ы)"));
        assertTrue(result.contains("logfile.log"));
        assertTrue(result.contains("Начальная дата"));
        assertTrue(result.contains("-"));
        assertTrue(result.contains("Конечная дата"));
        assertTrue(result.contains("-"));
        assertTrue(result.contains("Количество запросов"));
        assertTrue(result.contains("0"));
        assertTrue(result.contains("Невозможно отобразить таблицу: отсутствуют данные."));
    }
}
