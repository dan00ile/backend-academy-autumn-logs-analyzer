package backend.academy;

import backend.academy.io.LogAnalyzer;
import java.util.logging.Logger;
import lombok.experimental.UtilityClass;

@UtilityClass
public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        if (args == null || args.length == 0) {
            LOGGER.severe("Аргументов не приведено. Пожалуйста, напишите --help или"
                + " укажите путь к файлу с логами и другие параметры.");
            return;
        }
        LogAnalyzer logAnalyzer = new LogAnalyzer(args);
        logAnalyzer.analyzeLogs();
    }
}
