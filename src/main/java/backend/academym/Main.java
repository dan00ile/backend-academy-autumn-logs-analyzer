package backend.academym;

import backend.academym.io.LogAnalyzerArgs;
import backend.academym.io.LogAnalyzerArgsParser;
import backend.academym.io.ReportFileWriter;
import backend.academym.logProcessing.InitialValues;
import backend.academym.logProcessing.LogFilter;
import backend.academym.logProcessing.LogParser;
import backend.academym.logProcessing.LogRecord;
import backend.academym.logProcessing.LogReport;
import backend.academym.logProcessing.LogStatProcessor;
import backend.academym.logReader.FileLogReader;
import backend.academym.logReader.LogReader;
import backend.academym.logReader.URLLogReader;
import backend.academym.reportGenerator.AsciiDocReportGen;
import backend.academym.reportGenerator.MarkdownReportGen;
import backend.academym.reportGenerator.ReportGenerator;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.logging.Logger;
import java.util.stream.Stream;
import lombok.experimental.UtilityClass;

@UtilityClass
public class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    @SuppressWarnings("ReturnCount")
    public static void main(String[] args) {
        if (args == null || args.length == 0) {
            LOGGER.severe("Аргументов не приведено. Пожалуйста, напишите --help или"
                + " укажите путь к файлу с логами и другие параметры.");
        } else {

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
            } else {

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
    }
}
