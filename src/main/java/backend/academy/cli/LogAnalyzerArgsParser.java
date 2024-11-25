package backend.academy.cli;

import com.beust.jcommander.JCommander;
import com.beust.jcommander.ParameterException;
import lombok.Getter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class LogAnalyzerArgsParser {
    private String[] args;
    @Getter
    LogAnalyzerArgs arguments;

    public LogAnalyzerArgsParser(String[] args) {
        this.args = args;
        this.arguments = new LogAnalyzerArgs();
        parse();
    }

    private void parse() {
        JCommander jCommander = JCommander.newBuilder()
            .addObject(arguments)
            .programName("LogAnalyzer")
            .build();

        try {
            jCommander.parse(args);

            if (arguments.help()) {
                jCommander.usage();
            }
        } catch (ParameterException e) {
            System.err.println("Error: " + e.getMessage());
            jCommander.usage();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_DATE_TIME);
        } catch (DateTimeParseException e) {
            System.err.println("Неверный формат даты: " + dateTimeStr + ". Должен быть " +
                "предоставлен ISO8601 формат(например, 2024-08-31T12:00:00).");
            System.exit(1);
            return null;
        }
    }
}
