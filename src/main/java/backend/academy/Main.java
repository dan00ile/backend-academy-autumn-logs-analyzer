package backend.academy;

import backend.academy.io.LogAnalyzerArgsParser;
import backend.academy.io.LogAnalyzerArgs;
import backend.academy.logProcessing.InitialValues;
import backend.academy.logProcessing.LogFilter;
import backend.academy.logProcessing.LogParser;
import backend.academy.logProcessing.LogRecord;
import backend.academy.logProcessing.LogReport;
import backend.academy.logProcessing.LogStatProcessor;
import backend.academy.logReader.FileLogReader;
import backend.academy.logReader.LogReader;
import backend.academy.logReader.URLLogReader;
import backend.academy.reportGenerator.AsciiDocReportGen;
import backend.academy.reportGenerator.MarkdownReportGen;
import backend.academy.reportGenerator.ReportGenerator;
import java.time.LocalDateTime;
import java.util.logging.Logger;
import java.util.stream.Stream;
import backend.academy.io.ReportFileWriter;
import lombok.experimental.UtilityClass;

@UtilityClass
public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        if (args == null || args.length == 0) {
            LOGGER.severe("Аргументов не приведено. Пожалуйста, напишите --help или" +
                " укажите путь к файлу с логами и другие параметры.");
            return;
        }

        LogAnalyzerArgsParser argumentParser = new LogAnalyzerArgsParser(args);
        LogAnalyzerArgs arguments = argumentParser.arguments();

        LocalDateTime fromTime = argumentParser.parseDateTime(arguments.from());
        LocalDateTime toTime = argumentParser.parseDateTime(arguments.to());

        if (arguments.path().isEmpty()) {
            LOGGER.severe("Путь не может быть пустым.");
            return;
        }

        LogParser parser = new LogParser();
        LogReader reader = arguments.path().startsWith("http")
            ? new URLLogReader(parser)
            : new FileLogReader(parser);

        String[] filterFields = arguments.filterField().split(",");
        String[] filterValues = arguments.filterValue().split(",");
        if (filterFields.length != filterValues.length) {
            LOGGER.severe("Количество полей и значений фильтра не совпадает.");
            return;
        }

        try (Stream<LogRecord> logStream = reader.readLogStream(arguments.path())) {
            LogFilter filter = new LogFilter(filterFields, filterValues, fromTime, toTime);
            Stream<LogRecord> filteredLogStream = filter.filter(logStream);

            LogStatProcessor processor = new LogStatProcessor();
            LogReport report = processor.generateReport(filteredLogStream);

            InitialValues meta = new InitialValues(
                arguments.path(),
                fromTime,
                toTime,
                arguments.filterField(),
                arguments.filterValue()
            );

            ReportGenerator generator = "markdown".equalsIgnoreCase(arguments.format())
                ? new MarkdownReportGen()
                : new AsciiDocReportGen();

            if (arguments.format().equalsIgnoreCase("markdown")) {
                generator = new MarkdownReportGen();
            } else if (arguments.format().equalsIgnoreCase("adoc")) {
                generator = new AsciiDocReportGen();
            } else {
                LOGGER.severe("Неподдерживаемый формат отчета: " + arguments.format());
            }

            String output = generator.generateReport(report, meta);

            if (arguments.output() != null) {
                ReportFileWriter.writeToFile(output, arguments.output());
                System.out.println("Отчет сохранен в " + arguments.output());
            } else {
                System.out.println(output);
            }
        } catch (Exception e) {
            LOGGER.severe("Произошла ошибка при обработке потока логов: " + e.getMessage());
        }
    }
}
