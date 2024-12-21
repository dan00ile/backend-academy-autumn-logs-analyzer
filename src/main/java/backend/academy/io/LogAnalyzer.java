package backend.academy.io;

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
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.logging.Logger;
import java.util.stream.Stream;

public class LogAnalyzer {
    private static final Logger LOGGER = Logger.getLogger(LogAnalyzer.class.getName());

    private final LogAnalyzerArgs arguments;
    private final LogAnalyzerArgsParser argumentParser;

    public LogAnalyzer(String[] args) {
        this.argumentParser = new LogAnalyzerArgsParser(args);
        this.arguments = argumentParser.arguments();
    }

    @SuppressWarnings("ReturnCount")
    public void analyzeLogs() {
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

            InitialValues meta = InitialValues.builder().fileName(arguments.path()).startDate(fromTime)
                .endDate(toTime).filters(arguments.filterField()).values(arguments.filterValue()).build();

            ReportGenerator generator;

            if (arguments.format().equalsIgnoreCase("markdown")) {
                generator = new MarkdownReportGen();
            } else if (arguments.format().equalsIgnoreCase("adoc")) {
                generator = new AsciiDocReportGen();
            } else {
                LOGGER.severe("Неподдерживаемый формат отчета: " + arguments.format());
                return;
            }

            String output = generator.generateReport(report, meta);

            if (arguments.output() != null) {
                ReportFileWriter.writeToFile(output, arguments.output());
                LOGGER.info("Отчет сохранен в " + arguments.output());
            } else {
                PrintStream out = new PrintStream(System.out);
                out.print(output);
            }
        } catch (Exception e) {
            LOGGER.severe("Произошла ошибка при обработке потока логов: " + e.getMessage());
        }
    }
}
