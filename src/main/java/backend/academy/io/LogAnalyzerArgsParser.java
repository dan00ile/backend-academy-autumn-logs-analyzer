package backend.academy.io;

import com.beust.jcommander.JCommander;
import com.beust.jcommander.ParameterException;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LogAnalyzerArgsParser {
    private static final Logger logger = Logger.getLogger(LogAnalyzerArgsParser.class.getName());
    private final String[] args;
    @Getter
    LogAnalyzerArgs arguments;

    public LogAnalyzerArgsParser(String[] args) {
        this.args = args;
        this.arguments = new LogAnalyzerArgs();
        setupLogger();
        parse();
    }

    private void setupLogger() {
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.SEVERE);
        logger.addHandler(consoleHandler);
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
            logger.severe("Ошибка при парсинге аргументов: " + e.getMessage());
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
            logger.severe("Неверный формат даты: " + dateTimeStr
                + ". Предполагается ISO8601 формат(например, 2024-08-31T12:00:00).");
            System.exit(1);
            return null;
        }
    }
}
