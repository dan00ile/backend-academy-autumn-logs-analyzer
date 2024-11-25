package backend.academy.reportGenerator;

import backend.academy.InitialValues;
import backend.academy.LogReport;
import backend.academy.utils.HttpStatusDescriptions;
import lombok.NoArgsConstructor;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@NoArgsConstructor
public class MarkdownReportGen implements ReportGenerator {
    public String generateReport(LogReport stats, InitialValues metadata) { // + class CommandArgs
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        // Общая информация
        sb.append("#### Общая информация\n\n");
        sb.append("| Метрика | Значение |\n");
        sb.append("|--|--|\n");
        sb.append("| Файл(-ы) | `").append(metadata.fileName()).append("` |\n");
        sb.append("| Начальная дата | ")
            .append(metadata.startDate() != null ? metadata.startDate().format(dateFormatter) : "-").append(" |\n");
        sb.append("| Конечная дата | ")
            .append(metadata.endDate() != null ? metadata.endDate().format(dateFormatter) : "-").append(" |\n");
        sb.append("| Количество запросов | ").append(stats.totalRequests()).append(" |\n");
        sb.append("| Средний размер ответа | ").append(String.format("%.2f", stats.averageResponseSize())).append(" |\n");
        sb.append("| 95-й перцентиль | ").append(stats.percentile95ResponseSize()).append(" |\n\n");

        // Наиболее запрашиваемые ресурсы
        sb.append("#### Наиболее запрашиваемые ресурсы\n\n");
        sb.append("| Ресурс | Количество     |\n");
        sb.append("|--|--|\n");
        stats.topResources().forEach((resource, count) -> {
            sb.append("| ").append(resource).append(" | ").append(count).append(" |\n");
        });
        sb.append("\n");

        // Коды ответов
        sb.append("#### Коды ответов\n\n");
        sb.append("| Код | Расшифровка | Количество \n");
        sb.append("|--|--|--|\n");
        stats.statusCounts().forEach((status, count) -> {
            sb.append("| ").append(status).append(" | ")
                .append(HttpStatusDescriptions.getDescriptionByCode(status)).append(" | ")
                .append(count).append("\n");
        });

        return sb.toString();
    }
}
