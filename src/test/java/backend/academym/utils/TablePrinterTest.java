package backend.academym.utils;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TablePrinterTest {

    @Test
    void testPrintTable_validData() {
        String[] headers = {"ID", "Name", "Age"};
        String[][] data = {
            {"1", "Alice", "30"},
            {"2", "Bob", "25"},
            {"3", "Charlie", "35"}
        };

        String expectedOutput =
            "┏━━━━┳━━━━━━━━━┳━━━━━┓\n" +
                "┃ ID ┃ Name    ┃ Age ┃ \n" +
                "┃━━━━┃━━━━━━━━━┃━━━━━┃\n" +
                "┃ 1  ┃ Alice   ┃ 30  ┃ \n" +
                "┃ 2  ┃ Bob     ┃ 25  ┃ \n" +
                "┃ 3  ┃ Charlie ┃ 35  ┃ \n" +
                "┗━━━━┻━━━━━━━━━┻━━━━━┛\n";

        String result = TablePrinter.printTable(headers, data);
        assertEquals(expectedOutput, result);
    }

    @Test
    void testPrintTable_emptyData() {
        String[] headers = {"ID", "Name", "Age"};
        String[][] data = {};

        String expectedOutput = "Невозможно отобразить таблицу: отсутствуют данные.";
        String result = TablePrinter.printTable(headers, data);
        assertEquals(expectedOutput, result);
    }

    @Test
    void testPrintTable_emptyHeaders() {
        String[] headers = {};
        String[][] data = {
            {"1", "Alice", "30"},
            {"2", "Bob", "25"}
        };

        String expectedOutput = "Невозможно отобразить таблицу: отсутствуют данные.";
        String result = TablePrinter.printTable(headers, data);
        assertEquals(expectedOutput, result);
    }

    @Test
    void testPrintTable_singleRow() {
        String[] headers = {"ID", "Name"};
        String[][] data = {
            {"1", "Alice"}
        };

        String expectedOutput =
            "┏━━━━┳━━━━━━━┓\n" +
                "┃ ID ┃ Name  ┃ \n" +
                "┃━━━━┃━━━━━━━┃\n" +
                "┃ 1  ┃ Alice ┃ \n" +
                "┗━━━━┻━━━━━━━┛\n";

        String result = TablePrinter.printTable(headers, data);
        assertEquals(expectedOutput, result);
    }

    @Test
    void testPrintTable_singleColumn() {
        String[] headers = {"Name"};
        String[][] data = {
            {"Alice"},
            {"Bob"},
            {"Charlie"}
        };

        String expectedOutput =
            "┏━━━━━━━━━┓\n" +
                "┃ Name    ┃ \n" +
                "┃━━━━━━━━━┃\n" +
                "┃ Alice   ┃ \n" +
                "┃ Bob     ┃ \n" +
                "┃ Charlie ┃ \n" +
                "┗━━━━━━━━━┛\n";

        String result = TablePrinter.printTable(headers, data);
        assertEquals(expectedOutput, result);
    }

    @Test
    void testPrintTable_mixedColumnLengths() {
        String[] headers = {"ID", "Name", "Age"};
        String[][] data = {
            {"1", "Alice", "30"},
            {"2", "Bob", "25"},
            {"3", "Charlie", "345"}
        };

        String expectedOutput =
                "┏━━━━┳━━━━━━━━━┳━━━━━┓\n" +
                "┃ ID ┃ Name    ┃ Age ┃ \n" +
                "┃━━━━┃━━━━━━━━━┃━━━━━┃\n" +
                "┃ 1  ┃ Alice   ┃ 30  ┃ \n" +
                "┃ 2  ┃ Bob     ┃ 25  ┃ \n" +
                "┃ 3  ┃ Charlie ┃ 345 ┃ \n" +
                "┗━━━━┻━━━━━━━━━┻━━━━━┛\n";

        String result = TablePrinter.printTable(headers, data);
        assertEquals(expectedOutput, result);
    }
}
