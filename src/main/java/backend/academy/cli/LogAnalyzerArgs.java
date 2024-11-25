package backend.academy.cli;

import com.beust.jcommander.Parameter;
import lombok.Getter;

@Getter public class LogAnalyzerArgs {
    @Parameter(names = "--path", description = "Путь к лог-файлу(-ам) (поддерживает glob и url)", required = true)
    private String path;

    @Parameter(names = "--from", description = "Начальное время фильтрации логов (ISO8601 format)")
    private String from;

    @Parameter(names = "--to", description = "Конечное время фильтрации логов (ISO8601 format)")
    private String to;

    @Parameter(names = "--format", description = "Output format: markdown or adoc")
    private String format = "markdown";

    @Parameter(names = "--help", help = true, description = "Show help")
    private boolean help;
}
