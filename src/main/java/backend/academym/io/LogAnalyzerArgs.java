package backend.academym.io;

import com.beust.jcommander.Parameter;
import lombok.Getter;

@Getter public class LogAnalyzerArgs {
    @Parameter(names = "--path", description = "Путь к лог-файлу(-ам) (поддерживает glob и url)", required = true)
    private String path;

    @Parameter(names = "--from", description = "Начальное время фильтрации логов (ISO8601 format)")
    private String from;

    @Parameter(names = "--to", description = "Конечное время фильтрации логов (ISO8601 format)")
    private String to;

    @Parameter(names = "--format", description = "Формат вывода: markdown или adoc, по умолчанию: markdown")
    private String format = "markdown";

    @Parameter(names = "--output", description = "Вывод с сохранением в файл в выбранном формате")
    private String output;

    @Parameter(names = "--filter-field", description = "Поле для фильтрации логов (через запятую)")
    private String filterField;

    @Parameter(names = "--filter-value", description = "Значения для фильтрации логов (через запятую + wildcard)")
    private String filterValue;

    @Parameter(names = "--help", help = true, description = "Show help")
    private boolean help;
}
