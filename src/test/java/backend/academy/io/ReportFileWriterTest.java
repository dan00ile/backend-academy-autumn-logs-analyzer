package backend.academy.io;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class ReportFileWriterTest {
    private static final String TEST_OUTPUT = "Test Report Output";
    private static final String TEST_FILE_PATH = "src/test/java/backend/academy/io/testDirectory/report.md";
    private static final String TEST_FILE_PATH_DIRECTORY = "src/test/java/backend/academy/io/testDirectory";
    private static final String NON_EXISTENT_PATH = "src/test/java/backend/academy/io/nonExistentPath/report.md";

    @Test
    void testWriteToFile_Success() {
        ReportFileWriter.writeToFile(TEST_OUTPUT, TEST_FILE_PATH);

        File file = new File(TEST_FILE_PATH);
        assertTrue(file.exists());
        assertTrue(file.isFile());
    }

    @Test
    void testWriteToFile_CreateDirectory() {
        ReportFileWriter.writeToFile(TEST_OUTPUT, TEST_FILE_PATH);

        assertTrue(Files.exists(Paths.get(TEST_FILE_PATH_DIRECTORY)));
    }

    @Test
    void testWriteToFile_CreateParentDirectory() {
        ReportFileWriter.writeToFile(TEST_OUTPUT, NON_EXISTENT_PATH);

        assertTrue(Files.exists(Paths.get(NON_EXISTENT_PATH)));
    }

    @AfterEach
    void cleanUp() {
        deleteFileOrDirectory(new File(TEST_FILE_PATH_DIRECTORY));
        deleteFileOrDirectory(new File(TEST_FILE_PATH));
        deleteFileOrDirectory(new File(NON_EXISTENT_PATH));
    }

    private void deleteFileOrDirectory(File file) {
        if (file.exists()) {
            if (file.isDirectory()) {
                for (File f : Objects.requireNonNull(file.listFiles())) {
                    f.deleteOnExit();
                }
                file.deleteOnExit();
            } else {
                file.delete();
            }
        }
    }
}
