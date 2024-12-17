package backend.academy.io;

import com.beust.jcommander.JCommander;
import com.beust.jcommander.ParameterException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.Getter;

public class LogAnalyzerArgsParser {
    private static final Logger LOGGER = Logger.getLogger(LogAnalyzerArgsParser.class.getName());
    private final String[] args;
    @Getter
    private LogAnalyzerArgs arguments;

    public LogAnalyzerArgsParser(String[] args) {
        this.args = args;
        this.arguments = new LogAnalyzerArgs();
        setupLogger();
        parse();
    }

    private void setupLogger() {
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.SEVERE);
        LOGGER.addHandler(consoleHandler);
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
            LOGGER.severe("Ошибка при парсинге аргументов: " + e.getMessage());
            jCommander.usage();
        }
    }

    public LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_DATE_TIME);
        } catch (DateTimeParseException e) {
            LOGGER.severe("Неверный формат даты: " + dateTimeStr
                + ". Предполагается ISO8601 формат(например, 2024-08-31T12:00:00).");
            System.exit(1);
            return null;
        }
    }
}
