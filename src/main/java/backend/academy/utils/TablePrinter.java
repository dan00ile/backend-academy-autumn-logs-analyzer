package backend.academy.utils;

import lombok.experimental.UtilityClass;

@UtilityClass
public class TablePrinter {
    private static final String END = "\n";

    @SuppressWarnings("MultipleStringLiterals")
    public static String printTable(String[] headers, String[][] data) {
        StringBuilder sb = new StringBuilder();

        if (headers.length == 0 || data.length == 0) {
            return "Невозможно отобразить таблицу: отсутствуют данные.";
        }

        int[] maxColumnWidths = new int[headers.length];
        for (int i = 0; i < headers.length; i++) {
            maxColumnWidths[i] = headers[i].length();
        }

        for (String[] row : data) {
            for (int i = 0; i < row.length; i++) {
                maxColumnWidths[i] = Math.max(maxColumnWidths[i], row[i].length());
            }
        }

        printUpperBorder(sb, maxColumnWidths);

        sb.append("┃ ");
        for (int i = 0; i < headers.length; i++) {
            sb.append(String.format("%-" + maxColumnWidths[i] + "s", headers[i]));
            sb.append(" ┃ ");
        }
        sb.append(END);

        sb.append("┃");
        for (int i = 0; i < headers.length; i++) {
            sb.append("━".repeat(maxColumnWidths[i] + 2));
            sb.append("┃");
        }
        sb.append(END);

        for (String[] row : data) {
            sb.append("┃ ");
            for (int i = 0; i < row.length; i++) {
                sb.append(String.format("%-" + maxColumnWidths[i] + "s", row[i]));
                sb.append(" ┃ ");
            }
            sb.append(END);
        }

        printBottomBorder(sb, maxColumnWidths);

        return sb.toString();
    }

    private static void printUpperBorder(StringBuilder sb, int[] maxColumnWidths) {
        sb.append("┏");
        for (int maxColumnWidth : maxColumnWidths) {
            sb.append("━".repeat(maxColumnWidth + 2));
            sb.append("┳");
        }
        sb.setLength(sb.length() - 1);
        sb.append("┓").append(END);
    }

    private static void printBottomBorder(StringBuilder sb, int[] maxColumnWidths) {
        sb.append("┗");
        for (int maxColumnWidth : maxColumnWidths) {
            sb.append("━".repeat(maxColumnWidth + 2));
            sb.append("┻");
        }
        sb.setLength(sb.length() - 1);
        sb.append("┛").append(END);
    }
}
