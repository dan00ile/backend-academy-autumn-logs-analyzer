package backend.academy.io;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportFileWriterTest {
    private static final String TEST_OUTPUT = "Test Report Output";
    private static final String REPORT_FILE_NAME = "report.md";
    private static final String TEST_DIRECTORY_NAME = "testDirectory";

    @TempDir
    Path tempDir;

    @Test
    void testWriteToFile_Success() {
        Path reportFilePath = tempDir.resolve(TEST_DIRECTORY_NAME).resolve(REPORT_FILE_NAME);

        ReportFileWriter.writeToFile(TEST_OUTPUT, reportFilePath.toString());

        File file = reportFilePath.toFile();
        assertTrue(file.exists());
        assertTrue(file.isFile());
    }

    @Test
    void testWriteToFile_CreateDirectory() {
        Path reportFilePath = tempDir.resolve(TEST_DIRECTORY_NAME).resolve(REPORT_FILE_NAME);

        ReportFileWriter.writeToFile(TEST_OUTPUT, reportFilePath.toString());

        Path directoryPath = tempDir.resolve(TEST_DIRECTORY_NAME);
        assertTrue(Files.exists(directoryPath));
        assertTrue(Files.isDirectory(directoryPath));
    }

    @Test
    void testWriteToFile_CreateParentDirectory() {
        Path nonExistentPath = tempDir.resolve("nonExistentPath").resolve(REPORT_FILE_NAME);

        ReportFileWriter.writeToFile(TEST_OUTPUT, nonExistentPath.toString());

        assertTrue(Files.exists(nonExistentPath), "Файл должен быть создан");
        assertTrue(Files.isRegularFile(nonExistentPath));

        Path parentDir = nonExistentPath.getParent();
        assertTrue(Files.exists(parentDir), "Родительская директория должна быть создана");
        assertTrue(Files.isDirectory(parentDir));
    }
}
