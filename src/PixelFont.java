import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Locale;

final class PixelFont {
    private static final String GLYPHS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.%+/-:!?<>#'\",()";
    private static final String[] SMALL = {
        "010/101/111/101/101", "110/101/110/101/110", "011/100/100/100/011",
        "110/101/101/101/110", "111/100/110/100/111", "111/100/110/100/100",
        "011/100/101/101/011", "101/101/111/101/101", "111/010/010/010/111",
        "001/001/001/101/010", "101/101/110/101/101", "100/100/100/100/111",
        "101/111/111/101/101", "110/101/101/101/101", "010/101/101/101/010",
        "110/101/110/100/100", "010/101/101/111/011", "110/101/110/101/101",
        "011/100/010/001/110", "111/010/010/010/010", "101/101/101/101/111",
        "101/101/101/101/010", "101/101/111/111/101", "101/101/010/101/101",
        "101/101/010/010/010", "111/001/010/100/111", "111/101/101/101/111",
        "010/110/010/010/111", "110/001/010/100/111", "110/001/010/001/110",
        "101/101/111/001/001", "111/100/110/001/110", "011/100/110/101/010",
        "111/001/010/010/010", "010/101/010/101/010", "010/101/011/001/110",
        "000/000/000/000/010", "101/001/010/100/101", "000/010/111/010/000",
        "001/001/010/100/100", "000/000/111/000/000", "000/010/000/010/000",
        "010/010/010/000/010", "110/001/010/000/010", "001/010/100/010/001",
        "100/010/001/010/100", "101/111/101/111/101",
        "010/010/000/000/000", "101/101/000/000/000", "000/000/000/010/100",
        "001/010/010/010/001", "100/010/010/010/100"
    };
    private static final String[] LARGE = {
        "0e/11/11/1f/11/11/11", "1e/11/11/1e/11/11/1e", "0f/10/10/10/10/10/0f",
        "1e/11/11/11/11/11/1e", "1f/10/10/1e/10/10/1f", "1f/10/10/1e/10/10/10",
        "0f/10/10/17/11/11/0f", "11/11/11/1f/11/11/11", "1f/04/04/04/04/04/1f",
        "07/02/02/02/02/12/0c", "11/12/14/18/14/12/11", "10/10/10/10/10/10/1f",
        "11/1b/15/15/11/11/11", "11/19/15/13/11/11/11", "0e/11/11/11/11/11/0e",
        "1e/11/11/1e/10/10/10", "0e/11/11/11/15/12/0d", "1e/11/11/1e/14/12/11",
        "0f/10/10/0e/01/01/1e", "1f/04/04/04/04/04/04", "11/11/11/11/11/11/0e",
        "11/11/11/11/11/0a/04", "11/11/11/15/15/1b/11", "11/11/0a/04/0a/11/11",
        "11/11/0a/04/04/04/04", "1f/01/02/04/08/10/1f", "0e/11/13/15/19/11/0e",
        "04/0c/04/04/04/04/0e", "0e/11/01/06/08/10/1f", "1e/01/01/0e/01/01/1e",
        "02/06/0a/12/1f/02/02", "1f/10/10/1e/01/01/1e", "0e/10/10/1e/11/11/0e",
        "1f/01/02/04/08/08/08", "0e/11/11/0e/11/11/0e", "0e/11/11/0f/01/01/0e",
        "00/00/00/00/00/06/06", "19/19/02/04/08/13/13", "00/04/04/1f/04/04/00",
        "01/01/02/04/08/10/10", "00/00/00/1f/00/00/00", "00/06/06/00/06/06/00",
        "04/04/04/04/04/00/04", "0e/11/01/02/04/00/04", "01/02/04/08/04/02/01",
        "10/08/04/02/04/08/10", "0a/0a/1f/0a/1f/0a/0a",
        "04/04/08/00/00/00/00", "0a/0a/14/00/00/00/00", "00/00/00/00/00/04/08",
        "02/04/08/08/08/04/02", "08/04/02/02/02/04/08"
    };
    private static final int[][] SMALL_ROWS = decode(SMALL, 2);
    private static final int[][] LARGE_ROWS = decode(LARGE, 16);

    private PixelFont() {
    }

    private static int[][] decode(String[] glyphs, int radix) {
        int[][] rows = new int[glyphs.length][];
        for (int index = 0; index < glyphs.length; index++) {
            String[] source = glyphs[index].split("/");
            rows[index] = new int[source.length];
            for (int row = 0; row < source.length; row++) {
                rows[index][row] = Integer.parseInt(source[row], radix);
            }
        }
        return rows;
    }

    static void small(Graphics2D g, String text, int x, int y, Color color) {
        draw(g, text, x, y, color, SMALL_ROWS, 3, 1);
    }

    static void smallCentered(Graphics2D g, String text, int x, int y, Color color) {
        small(g, text, x - width(text, 3, 1) / 2, y, color);
    }

    static void large(Graphics2D g, String text, int x, int y, Color color, int scale) {
        draw(g, text, x, y, color, LARGE_ROWS, 5, scale);
    }

    static void largeCentered(Graphics2D g, String text, int x, int y, Color color, int scale) {
        large(g, text, x - width(text, 5, scale) / 2, y, color, scale);
    }

    private static int width(String text, int glyphWidth, int scale) {
        return Math.max(0, text.length() * (glyphWidth + 1) - 1) * scale;
    }

    private static void draw(Graphics2D g, String text, int x, int y, Color color,
                             int[][] rows, int glyphWidth, int scale) {
        String upper = text.toUpperCase(Locale.ROOT);
        g.setColor(color);
        for (int index = 0; index < upper.length(); index++) {
            int glyph = GLYPHS.indexOf(switch (upper.charAt(index)) {
                case '’', '‘' -> '\'';
                case '“', '”' -> '"';
                default -> upper.charAt(index);
            });
            if (glyph >= 0) {
                for (int row = 0; row < rows[glyph].length; row++) {
                    int bits = rows[glyph][row];
                    for (int column = 0; column < glyphWidth; column++) {
                        if ((bits & (1 << (glyphWidth - 1 - column))) != 0) {
                            g.fillRect(x + column * scale, y + row * scale, scale, scale);
                        }
                    }
                }
            }
            x += (glyphWidth + 1) * scale;
        }
    }
}
