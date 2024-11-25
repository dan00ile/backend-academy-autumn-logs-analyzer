package backend.academy.reportGenerator;

import backend.academy.InitialValues;
import backend.academy.LogReport;
import backend.academy.utils.ColorPrinter;
import backend.academy.utils.HttpStatusDescriptions;
import backend.academy.utils.TablePrinter;
import java.awt.Color;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class AsciiDocReportGen implements ReportGenerator {
    public String generateReport(LogReport stats, InitialValues metadata) {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        ColorPrinter titles = new ColorPrinter(Color.DARK_GRAY, Color.WHITE, System.out);

        sb.append(titles.colorWithBack("Общая информация")).append("\n\n");

        String[] generalInfoHeaders = {"Метрика", "Значение"};
        String[][] generalInfoData = {
            {"Файл(-ы)", metadata.fileName()},
            {"Начальная дата", metadata.startDate() != null ? metadata.startDate().format(dateFormatter) : "-"},
            {"Конечная дата", metadata.endDate() != null ? metadata.endDate().format(dateFormatter) : "-"},
            {"Количество запросов", String.valueOf(stats.totalRequests())},
            {"Средний размер ответа", String.format("%.2f", stats.averageResponseSize())},
            {"95-й перцентиль", String.format("%.2f", stats.percentile95ResponseSize())}
        };
        sb.append(TablePrinter.printTable(generalInfoHeaders, generalInfoData));
        sb.append("\n\n");

        sb.append(titles.colorWithBack("Наиболее запрашиваемые ресурсы")).append("\n\n");

        Map<String, Integer> topResources = stats.topResources();
        String[] resourceHeaders = {"Ресурс", "Количество"};
        String[][] resourceData = topResources.entrySet().stream()
            .map(entry -> new String[] {entry.getKey(), String.valueOf(entry.getValue())})
            .toArray(String[][]::new);
        sb.append(TablePrinter.printTable(resourceHeaders, resourceData));
        sb.append("\n\n");

        sb.append(titles.colorWithBack("Коды ответов")).append("\n\n");
        Map<Integer, Integer> statusCounts = stats.statusCounts();
        String[] statusHeaders = {"Код", "Расшифровка", "Количество"};
        String[][] statusData = statusCounts.entrySet().stream()
            .map(entry -> new String[] {
                String.valueOf(entry.getKey()),
                HttpStatusDescriptions.getDescriptionByCode(entry.getKey()),
                String.valueOf(entry.getValue())
            })
            .toArray(String[][]::new);
        sb.append(TablePrinter.printTable(statusHeaders, statusData));

        return sb.toString();
    }
}
