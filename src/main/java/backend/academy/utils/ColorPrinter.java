package backend.academy.utils;

import java.awt.Color;
import java.io.PrintStream;

public class ColorPrinter {
    private static final int CHAR_ANSI = 27;
    private final String textColor;
    private final String backgroundColor;
    private final PrintStream outputStream;

    public ColorPrinter(Color text, Color back, PrintStream out) {
        this.textColor = colorToAnsi(text);
        this.backgroundColor = colorToAnsi(back);
        this.outputStream = out;
    }

    private String colorToAnsi(Color color) {
        return color.getRed() + ";" + color.getGreen() + ";" + color.getBlue();
    }

    private String colorize(Object text) {
        return (char) CHAR_ANSI + "[38;2;" + textColor + ";48;2;"
            + backgroundColor + "m" + text + (char) CHAR_ANSI + "[m";
    }

    private String colorizeNoBackground(Object text) {
        return (char) CHAR_ANSI + "[38;2;" + textColor + ";48;2;"
            + "m" + text + (char) CHAR_ANSI + "[m";
    }

    public String colorNoBack(Object text) {
        return colorizeNoBackground(text);
    }

    public String colorWithBack(Object text) {
        return colorize(text);
    }
}
