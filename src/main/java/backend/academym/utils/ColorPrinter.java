package backend.academym.utils;

import java.awt.Color;

public class ColorPrinter {
    private static final String ANSI_START = "[38;2;";
    private static final String ANSI_END = ";48;2;";
    private static final int CHAR_ANSI = 27;
    private final String textColor;
    private final String backgroundColor;

    public ColorPrinter(Color text, Color back) {
        this.textColor = colorToAnsi(text);
        this.backgroundColor = colorToAnsi(back);
    }

    private String colorToAnsi(Color color) {
        return color.getRed() + ";" + color.getGreen() + ";" + color.getBlue();
    }

    private String colorize(Object text) {
        return (char) CHAR_ANSI + ANSI_START + textColor + ANSI_END
            + backgroundColor + "m" + text + (char) CHAR_ANSI + "[m";
    }

    private String colorizeNoBackground(Object text) {
        return (char) CHAR_ANSI + ANSI_START + textColor + ANSI_END
            + "m" + text + (char) CHAR_ANSI + "[m";
    }

    public String colorNoBack(Object text) {
        return colorizeNoBackground(text);
    }

    public String colorWithBack(Object text) {
        return colorize(text);
    }
}
