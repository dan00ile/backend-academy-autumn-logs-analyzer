package backend.academym.reportGenerator;

import backend.academym.logProcessing.InitialValues;
import backend.academym.logProcessing.LogReport;
import backend.academym.utils.HttpStatusDescriptions;
import java.time.format.DateTimeFormatter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class MarkdownReportGen implements ReportGenerator {
    private static final String TABLE_SEPARATOR = "|--|--|\n";
    private static final String TABLE_LINE_SEPARATOR = " |\n";

    @SuppressWarnings({"MagicNumber", "MultipleStringLiterals"})
    public String generateReport(LogReport stats, InitialValues metadata) {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        sb.append("#### Общая информация\n\n");
        sb.append("| Метрика | Значение |\n");
        sb.append(TABLE_SEPARATOR);
        sb.append("| Файл(-ы) | `").append(metadata.fileName()).append("` |\n");
        sb.append("| Начальная дата | ")
            .append(metadata.startDate() != null ? metadata.startDate().format(dateFormatter) : "-")
            .append(TABLE_LINE_SEPARATOR);
        sb.append("| Конечная дата | ")
            .append(metadata.endDate() != null ? metadata.endDate().format(dateFormatter) : "-")
            .append(TABLE_LINE_SEPARATOR);
        sb.append("| Используемые фильтры | ")
            .append(metadata.filters() != null ? metadata.filters() : "-").append(TABLE_LINE_SEPARATOR);
        sb.append("| Зн-е каждого фильтра | ")
            .append(metadata.values() != null ? metadata.values() : "-").append(TABLE_LINE_SEPARATOR);
        sb.append("| Количество запросов | ").append(stats.totalRequests()).append(TABLE_LINE_SEPARATOR);
        sb.append("| Средний размер ответа | ").append(String.format("%.2f", stats.averageResponseSize()))
            .append(TABLE_LINE_SEPARATOR);
        sb.append("| 95-й перцентиль | ").append(String.format("%.2f", stats.percentile95ResponseSize()))
            .append(" |\n\n");

        sb.append("#### Наиболее запрашиваемые ресурсы\n\n");
        sb.append("| Ресурс | Количество     |\n");
        sb.append(TABLE_SEPARATOR);
        stats.topResources().forEach((resource, count) -> {
            sb.append("| ").append(resource).append(" | ").append(count).append(TABLE_LINE_SEPARATOR);
        });
        sb.append("\n");

        sb.append("#### Коды ответов\n\n");
        sb.append("| Код | Расшифровка | Количество \n");
        sb.append("|--|--|--|\n");
        stats.statusCounts().forEach((status, count) -> {
            sb.append("| ").append(status).append(" | ")
                .append(HttpStatusDescriptions.getDescriptionByCode(status)).append(" | ")
                .append(count).append("\n");
        });
        sb.append("\n");

        sb.append("#### Топ-5 IP-адресов по количеству запросов\n\n");
        sb.append("| IP-адрес | Количество запросов |\n");
        sb.append(TABLE_SEPARATOR);
        stats.topIPs().forEach((ip, count) -> {
            sb.append("| ").append(ip).append(" | ").append(count).append(TABLE_LINE_SEPARATOR);
        });
        sb.append("\n");

        sb.append("#### Топ-3 HTTP User-Agent\n\n");
        sb.append("| HTTP User-Agent | Количество запросов |\n");
        sb.append(TABLE_SEPARATOR);
        stats.topUserAgents().forEach((userAgent, count) -> {
            sb.append("| ").append(userAgent).append(" | ").append(count).append(TABLE_LINE_SEPARATOR);
        });

        return sb.toString();
    }
}
