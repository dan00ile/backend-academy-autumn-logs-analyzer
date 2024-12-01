package backend.academym.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.*;

class ColorPrinterTest {

    private ColorPrinter colorPrinter;

    @BeforeEach
    void setUp() {
        colorPrinter = new ColorPrinter(Color.RED, Color.BLUE);
    }

    @Test
    void testColorizeString() {
        String result = colorPrinter.colorWithBack("Test");
        String expected = "\u001B[38;2;255;0;0;48;2;0;0;255mTest\u001B[m";
        assertEquals(expected, result);
    }

    @Test
    void testColorizeNoBackgroundString() {
        String result = colorPrinter.colorNoBack("Test");
        String expected = "\u001B[38;2;255;0;0;48;2;mTest\u001B[m";
        assertEquals(expected, result);
    }

    @Test
    void testColorizeInt() {
        String result = colorPrinter.colorWithBack(123);
        String expected = "\u001B[38;2;255;0;0;48;2;0;0;255m123\u001B[m";
        assertEquals(expected, result);
    }

    @Test
    void testColorizeNoBackgroundInt() {
        String result = colorPrinter.colorNoBack(321);
        String expected = "\u001B[38;2;255;0;0;48;2;m321\u001B[m";
        assertEquals(expected, result);
    }


    @Test
    void testColorizeDifferentColors() {
        ColorPrinter colorPrinterGreenYellow = new ColorPrinter(Color.GREEN, Color.YELLOW);
        String result = colorPrinterGreenYellow.colorWithBack("Hello");
        String expected = "\u001B[38;2;0;255;0;48;2;255;255;0mHello\u001B[m";
        assertEquals(expected, result);
    }

    @Test
    void testNullText() {
        String result = colorPrinter.colorWithBack(null);
        String expected = "\u001B[38;2;255;0;0;48;2;0;0;255mnull\u001B[m";
        assertEquals(expected, result);
    }
}
