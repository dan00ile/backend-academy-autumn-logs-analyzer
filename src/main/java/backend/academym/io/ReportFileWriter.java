package backend.academym.io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ReportFileWriter {
    private static final Logger LOGGER = Logger.getLogger(ReportFileWriter.class.getName());

    public static void writeToFile(String output, String filePath) {
        File file = new File(filePath);

        if (file.isDirectory()) {
            file = new File(filePath + File.separator + "report.md");
        }

        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            writer.write(output);
        } catch (IOException e) {
            LOGGER.severe("Ошибка при записи отчета в файл: " + e.getMessage());
        }
    }
}
