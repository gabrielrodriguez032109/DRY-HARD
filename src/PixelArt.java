import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;

/** All room tiles, equipment, and characters are painted at native resolution. */
final class PixelArt {
    private static final int ROOM_TOP = 30;
    private static final int ROOM_BOTTOM = 131;
    private static final int WALL_TOP = 42;
    private static final int WALL_BOTTOM = 116;
    private static final int WALL_LEFT = 10;
    private static final int WALL_RIGHT = 310;

    private static final String[] PALETTE_NAMES = {
        "Mildly Depressing Beige", "Terracotta", "Cobalt Blue", "Warm Cream"
    };
    private static final Color[] ACCENTS = colors(0xebc399, 0xffae8c, 0xa9c8ff, 0xffe0a7);
    private static final Color[] WALL_TOP_COLORS = colors(0x917d71, 0x9b655c, 0x4b6b9a, 0xaf9974);
    private static final Color[] WALL_BOTTOM_COLORS = colors(0x68574f, 0x704a4a, 0x374a73, 0x826e55);

    private static final Color[] WOOD = colors(0x261d2b, 0x43303a, 0x68473f, 0x926451, 0xb18462);
    private static final String[] GRAIN = {
        "3333333333344443333333323333333333333323333333333333344333333332",
        "2223332222222222222233333222222222222222222223322222222222222222",
        "1111111111122222211111122111111111111112222211111111112222111111",
        "2222211111111111111111111111122222211111111111111112222221111111",
        "0001111100000000011100000000000000000000011111000000000001110000"
    };
    private static final String[] CROWN = {
        "4444444444444444",
        "3333333333333334",
        "2232222223322222",
        "1111111111111111",
        "1011111111011111"
    };
    private static final String[] FLOOR_PLANK = {
        "2222222222222222222222222222222222222222",
        "1111112211111111111111111211111111111111",
        "1011111111111111111011111111111111111111",
        "0111111111111111111111111111101111111111"
    };
    private static final Color[] FLOOR = colors(0x211d2b, 0x2b2532, 0x372d39);

    private static final String[][] FLY_FRAMES = {
        {
            "...2...2...", "..242.242..", "..142.241..", "...21112...",
            "....103....", "...11011...", "..1.111.1..", "....1.1...."
        },
        {
            "...........", "...........", ".222...222.", "23421112432",
            ".222103222.", "...11011...", "..1.111.1..", "....1.1...."
        }
    };
    private static final Color[] FLY_COLORS = colors(0x566275, 0x181925, 0xa3bdad, 0xffbd7a, 0xe0e8be);
    private static final String[] GNAT = {
        "..2.2..", ".22122.", "...13..", "..111..", "...1..."
    };
    private static final String[][] HORSEFLY_WINGS = {
        {
            "....1.............1....", "...121...........121...", "..12231.........13221..",
            "..123221.......122321..", "...122221.....122221...", "....112221...122211....",
            "......1111...1111......", "......................."
        },
        {
            ".......................", ".......................", ".......................",
            ".1111.............1111.", "1222211.........1122221", "123222211.....112222321",
            ".122222221...122222221.", "..11111111...11111111.."
        }
    };
    private static final String[] HORSEFLY = {
        "....1.....1....", ".....1...1.....", ".....14441.....", "....1455541....", "...145555541...",
        ".1117171717111.", "..1777177711...", "...14444441....", "..141646141....", ".1.1144411.1...",
        "....1466641....", "...1.14441.1...", "......111......"
    };
    private static final Color[] HORSEFLY_COLORS = colors(
        0x282133, 0x271d2b, 0x8294ad, 0xcbccc1, 0x815963, 0xb48473, 0xd2a370, 0x141621
    );
    private static final Color[] HORSEFLY_HIT = colors(
        0x282133, 0x4c242f, 0xcc9b9b, 0xffd8b5, 0xd57369, 0xffb78e, 0xffdc9b, 0x141621
    );

    private static final String[] HAND = {
        "000000000.......................",
        "111111110.......................",
        "166666510000.........000000000..",
        "1655555102220000000002222222220.",
        "15556551233333333333344444444220",
        "15556551233333333333333333323320",
        "1555655123333333333332222222220.",
        "155565512333322233322000000000..",
        "15556551233323223322220.........",
        "15556551233323222222220.........",
        "1655555123332232222200..........",
        "16666651022222222200............",
        "155555510000000000..............",
        "111111110.......................",
        "000000000......................."
    };
    private static final Color[] HAND_COLORS = colors(0x292135, 0x38435b, 0xbb6f69, 0xe49c82, 0xffcea0, 0x645575, 0x8f7594);
    private static final String[] KEVIN_HAND = {
        "00000000000...................", "15566666550........00000000...",
        "1565555655500....002222222200.", "156565565552200002333333333320",
        "156655565552333333444444444430", "156565565552333333333333333320",
        "15655556555233333322222222220.", "1556666655523323230000000000..",
        "155555565552333222222200......", "1555555655502222222220........",
        "155555565550020222000.........", "0000000000000000000..........."
    };
    private static final Color[] KEVIN_COLORS = colors(0x332137, 0x953d51, 0xae696c, 0xe49178, 0xffc7a0, 0x6f3e59, 0xdd9d74);
    private static final Color[] KEVIN_HIT = colors(0x442333, 0xd24759, 0xe98477, 0xffb392, 0xffe2b0, 0xa54460, 0xf0c292);
    private static final String[] BRUSH = {
        "44............", "443...........", "4433..........", ".43332........",
        "..33321.......", "...33201......", "....20151.....", ".....15151....",
        "......15151...", ".......15151..", "........15151.", ".........15151",
        "..........1511", "...........11."
    };
    private static final Color[] BRUSH_COLORS = colors(0x637f91, 0x221e30, 0xc58c64, 0xf7cf8a, 0xc7f3b1, 0xd56a56);

    private static final String[] FAN = {
        "......0000000000......", "....00222222222200....", "...0223444444432200...",
        "..023401111111042320..", ".02301111111111103220.", ".02011111111111111020.",
        "0201111111111111111020", "0211111111111111111120", "0211111111111111111120",
        "0211111111111111111120", "0211111111111111111120", "0201111111111111111020",
        ".02011111111111111020.", ".02301111111111103220.", "..023401111111042320..",
        "...0223444444432200...", "....00222222222200....", "......0000000000......",
        ".........02320........", ".........02320........", "........0023200.......",
        "......00223332200.....", "......00000000000....."
    };
    private static final String[][] FAN_BLADES = {
        { "....33.....", "...333.....", "....32.....", ".....2.....", ".....2.....",
          "2222242222.", "333232..333", "..3332...33", ".....2.....", ".....33....", "....333...." },
        { "...........", ".33........", ".333...33..", "..332..333.", "....22.332.",
          ".....4232..", "...2222....", "..233..33..", ".333...333.", "..33....33.", "..........." },
        { ".....333...", ".....333...", ".....23....", ".....2.....", ".233.2.....",
          ".333242333.", "...232.3333", ".....2...22", "....32.....", "....333....", "....33....." },
        { "...........", "........33.", "...33..333.", "..333.233..", "...2322....",
          "....242....", "...22.232..", "..332..333.", ".333....33.", ".33........", "..........." }
    };
    private static final Color[] FAN_COLORS = colors(0x1f2835, 0x3e5c66, 0x668e8b, 0x9dc0a1, 0xd4dbb2);
    private static final String[] LAMP = {
        "...........00...........", "...........23...........", "...........23...........",
        "..........0230..........", ".........023320.........", ".......0023333200.......",
        "......023333333320......", ".....02344333333320.....", "....0234433333333320....",
        "...023333333333333320...", "..02333333333333333320..", ".0233333333333333333320.",
        "022222222222222222222220", ".5555555555555555555555."
    };
    private static final Color[] LAMP_COLORS = colors(0x312b37, 0x553737, 0x704745, 0xbf7752, 0xe7a374, 0xffdc8f);
    private static final String[] ZAPPER = {
        "...0000000000..", "..022222222230.", ".02333333333330", ".02555555555530",
        ".02000000000030", ".02144444444130", ".02000000000030", ".02144444444130",
        ".02000000000030", ".02144444444130", ".02000000000030", ".02333333333330",
        "..020003333320.", "...0000000000..", ".....0........."
    };
    private static final Color[] ZAPPER_COLORS = colors(0x222336, 0x4a457a, 0x646287, 0x9394b3, 0xadadf5, 0xd1c9ff);
    private static final String[] DEHUMIDIFIER = {
        "....00000000000000....", "...0222222222222230...", "..024444444443333330..",
        "..024444444443333330..", ".02444444444443333330.", ".02444444444442333330.",
        ".02444000004442233330.", ".02444005004442233330.", ".02444444444442333330.",
        ".02440000000442333330.", ".02441111111442333330.", ".02440000000442333330.",
        ".02441111111442333330.", ".02440000000442333330.", ".02444444444442333330.",
        ".02222222222222222220.", "..000000000000000000..", "...00.........000....."
    };
    private static final Color[] DEHUMIDIFIER_COLORS = colors(0x242d3b, 0x71898a, 0x77928a, 0x9fafac, 0xcbd6bd, 0x88e6d0);

    private static final String[][] ICONS = {
        {
            "...0000...", "..022230..", ".02342330.", "0234442330", "0224442230",
            "0232442330", ".02342330.", "..023230..", "...020....", "..022230..", ".0000000.."
        },
        {
            "....00....", "....20....", "...0220...", "..023320..", ".02333320.",
            "0233333320", ".44444444.", "...4..4...", "..4....4..", ".........."
        },
        {
            "..000000..", ".02333330.", ".02444430.", ".02000030.", ".02444430.",
            ".02000030.", ".02444430.", ".02000030.", ".02334330.", "..000000.."
        },
        {
            "....000...", "....040...", "....020...", "....020...", "..00200...", ".0232330..",
            "023333330.", "034343430.", "034343430.", ".0000000.."
        },
        {
            "..000000..", ".02333320.", ".03444430.", "0234043320", "0234443320",
            "0230003320", "0232223320", "0230003320", ".03333330.", "..000000.."
        }
    };
    private static final Color[][] ICON_COLORS = {
        colors(0x1a2430, 0x38555f, 0x598986, 0x9ec5a4, 0xc6deb3),
        colors(0x241d2b, 0x593c40, 0x98654c, 0xd8955d, 0xffdc96),
        colors(0x211f31, 0x504b7a, 0x7b74a7, 0xa3a5d1, 0xd5c1ff),
        colors(0x251e2d, 0x674b74, 0x98687f, 0xd395a0, 0xffc989),
        colors(0x202b35, 0x537377, 0x7b9c99, 0x9fbab2, 0xcfe6c9)
    };
    private static final Color[] ICON_DISABLED = colors(0x222939, 0x354457, 0x526373, 0x748596, 0x9aa9ad);

    private static final Color STORY_INK = new Color(0x171923);
    private static final String[] BUCKET = {
        "...00000000000...", "..0133333333310..", ".013555555553310.", "01223333333332210",
        "01111111111111110", ".026222222222220.", ".026232223222220.", ".026244444322220.",
        ".026244544322220.", ".026244444322220.", "..0624444432220..", "..0622322232220..",
        "..0622222222220..", "...00000000000..."
    };
    private static final Color[] BUCKET_COLORS = colors(0x24212c, 0x393944, 0xa7745d, 0xd6ad87, 0xd8bd9e, 0xf5d3a5, 0xb9876e);
    private static final String[] CHAIR = {
        "....0000...............", "...022220..............", "...0233220.............",
        "...02333320............", "...023433320...........", "....023333320..........",
        "....0234333320.........", ".....0233333320........", ".....023433333200000...",
        "......023333333044440..", "......023433333033330..", ".......022222220222220.",
        ".......011000002333320.", "........010222222222230", ".......0102333333333330",
        ".......0102343434343320", "......01002222222222220", "......0100010000000000.",
        ".....0100010000100.....", ".....010010000100......", "....010010000100.......",
        "....011000000100.......", "...011000000100........", "...0000000..000000....."
    };
    private static final Color[] CHAIR_COLORS = colors(0x262333, 0xa1988b, 0x4b6f6e, 0x6e9b82, 0xaac2a1);
    private static final String[] SPLAT = {
        "......1..........", "...1.111......1..", "....1110..1......", ".....11011.......",
        ".......1011121...", ".1...11000011..1.", "..1.111020111....", "...111000211.....",
        "....110001111....", "......11111101...", ".....11..11..11..", "...1.1.....1..1..",
        "...1.........1..."
    };
    private static final Color[] SPLAT_COLORS = colors(0x2b2130, 0x514144, 0x9d6558);
    private static final String[] NARRATOR_FACE = {
        "................", ".....00000......", "...002222200....", "..02222222220...",
        "..02233333320...", ".02222222222220.", "000011111110000.", "..0144565440....",
        "..0144050440....", "..0144555440....", "...145555440....", "...14777740.....",
        "...01444440.....", "....004440......", ".....0880.......", ".....0000......."
    };
    private static final String[] NARRATOR_BODY = {
        "........000.........", ".....000533000......", "...0035555553300....",
        "..033535553535330...", "..033535553535330...", ".03355355555353330..",
        ".03305375575353330..", ".03305555555550330..", ".03305555555550330..",
        ".04405555555550440..", "..440555555555044...", "....00555555500.....",
        ".....038888830......", ".....038808830......", ".....038808830......",
        ".....038808830......", ".....038808830......", ".....000000000......",
        "....01110011110.....", "....00000000000....."
    };
    private static final Color[] NARRATOR_COLORS = colors(
        0x242332, 0x56505d, 0x7c364c, 0xa86961, 0xd3a18a, 0xf2c4a1, 0x423a47, 0xc5b6ad, 0x556675
    );
    private static final Color[] NARRATOR_CLOTHES = colors(
        0x222332, 0x574a4e, 0x7c364c, 0xb4a79a, 0xd39a84, 0x5c6d82, 0x423a47, 0xdab476, 0x414e68
    );
    private static final String[] LANDLORD_FACE = {
        ".......00000....", ".....001111100..", "....0111111110..", "...011111111110.",
        "...011333333310.", "...013344443310.", "...013043403310.", "...01334333310..",
        "...01334433310..", "...01330033310..", "....013333310...", ".....0133310....",
        "......02220.....", "......00000....."
    };
    private static final String[] LANDLORD_BODY = {
        ".......000000......", "....00012321000....", "...0055151555500...",
        "..055555151555550..", "..055555515555550..", ".05555555255555550.",
        ".05555555255555550.", ".05505555255505550.", ".05505555555505550.",
        ".03305555555505330.", "..330555555550330..", "....0055555500.....",
        ".....01111110......", ".....01101110......", ".....01101110......",
        ".....01101110......", ".....01101110......", ".....000000000.....",
        "....01110011110....", "....00000000000...."
    };
    private static final Color[] LANDLORD_COLORS = colors(0x23232e, 0x47414f, 0x9e515b, 0xcd967a, 0xefbf98, 0x587067);
    private static final String[] CASH = {
        ".00000000000.", "0122222222210", "0123332232210", "012323232201.",
        "012333223201.", "01222222201..", "0000000000..."
    };
    private static final Color[] CASH_COLORS = colors(0x292839, 0x597863, 0x8dab7f, 0xc1c491);
    private static final String[] MIC = {
        "...0000", "..01210", ".012210", ".01110.", "..0110.", "..030..", ".030...",
        "030....", "00....."
    };
    private static final Color[] MIC_COLORS = colors(0x292333, 0x596470, 0xc4b6a6, 0x926759);
    private static final BufferedImage[] ROOMS = new BufferedImage[PALETTE_NAMES.length];

    private PixelArt() {
    }

    static String paletteName(int index) {
        return PALETTE_NAMES[Math.floorMod(index, PALETTE_NAMES.length)];
    }

    static Color paletteAccent(int index) {
        return ACCENTS[Math.floorMod(index, ACCENTS.length)];
    }

    static void drawRoom(Graphics2D g, int palette, double dryPercent, double time) {
        int index = Math.floorMod(palette, PALETTE_NAMES.length);
        if (ROOMS[index] == null) {
            ROOMS[index] = makeRoom(index);
        }
        g.drawImage(ROOMS[index], 0, ROOM_TOP, null);
        drawSheen(g, index, dryPercent, time);
    }

    private static BufferedImage makeRoom(int index) {
        BufferedImage room = new BufferedImage(320, ROOM_BOTTOM - ROOM_TOP + 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = room.createGraphics();
        g.translate(0, -ROOM_TOP);
        rect(g, new Color(0x202330), 0, ROOM_TOP, 320, ROOM_BOTTOM - ROOM_TOP + 1);
        rect(g, new Color(0x313341), 0, 32, 320, 1);
        rect(g, new Color(0x262734), 0, 33, 320, 3);

        for (int y = WALL_TOP; y < WALL_BOTTOM; y++) {
            double amount = (y - WALL_TOP) / (double) (WALL_BOTTOM - WALL_TOP);
            Color tint = mix(WALL_TOP_COLORS[index], WALL_BOTTOM_COLORS[index], amount);
            rect(g, tint, WALL_LEFT, y, WALL_RIGHT - WALL_LEFT, 1);
        }

        Random random = new Random(106940);
        for (int dot = 0; dot < 3700; dot++) {
            int x = WALL_LEFT + random.nextInt(WALL_RIGHT - WALL_LEFT - 4);
            int y = WALL_TOP + random.nextInt(WALL_BOTTOM - WALL_TOP - 3);
            Color tint = dot % 3 == 0 ? new Color(214, 237, 198, 17) : new Color(25, 29, 39, 20);
            rect(g, tint, x, y, dot % 13 == 0 ? 3 : 1, dot % 19 == 0 ? 2 : 1);
        }
        for (int chip = 0; chip < 155; chip++) {
            int x = WALL_LEFT + random.nextInt(WALL_RIGHT - WALL_LEFT - 9);
            int y = WALL_TOP + 3 + random.nextInt(WALL_BOTTOM - WALL_TOP - 9);
            rect(g, new Color(26, 27, 36, 17), x, y, random.nextInt(5) + 3, 1);
            rect(g, new Color(236, 233, 201, 19), x - 1, y + 1, 4, 1);
        }
        paintRollerBands(g);

        rect(g, new Color(27, 29, 42, 42), WALL_LEFT, WALL_TOP, 300, 1);
        rect(g, new Color(27, 29, 42, 29), WALL_LEFT, WALL_TOP + 1, 300, 2);
        rect(g, new Color(25, 25, 36, 37), WALL_LEFT, WALL_TOP, 2, 74);
        rect(g, new Color(25, 25, 36, 43), WALL_RIGHT - 2, WALL_TOP, 2, 74);
        rect(g, new Color(23, 21, 30, 34), WALL_LEFT, WALL_BOTTOM - 2, 300, 2);

        for (int x = 0; x < 320; x += CROWN[0].length()) {
            drawMap(g, CROWN, WOOD, x, 36, false);
        }
        rect(g, WOOD[0], 0, 41, 320, 1);
        drawSideRail(g, 0, false);
        drawSideRail(g, 310, true);
        for (int x = 0; x < 320; x += GRAIN[0].length()) {
            drawMap(g, GRAIN, WOOD, x, 116, false);
        }
        rect(g, new Color(0x523a3e), 0, 115, 320, 1);
        rect(g, new Color(0x241f2c), 0, 121, 320, 1);
        for (int y = 122; y < ROOM_BOTTOM; y += FLOOR_PLANK.length) {
            for (int x = -12 + (y % 3) * 7; x < 320; x += FLOOR_PLANK[0].length()) {
                drawMap(g, FLOOR_PLANK, FLOOR, x, y, false);
            }
        }
        for (int x = 20; x <= 320; x += 40) {
            rect(g, FLOOR[0], x, 123, 1, 2);
            rect(g, FLOOR[0], x - 15, 127, 1, 3);
        }
        for (int x : new int[] { 18, 72, 129, 191, 251, 301 }) {
            rect(g, WOOD[0], x, 39, 1, 1);
            rect(g, WOOD[2], x, 118, 1, 1);
        }
        rect(g, new Color(0x3f3944), 0, ROOM_BOTTOM, 320, 1);

        g.dispose();
        return room;
    }

    private static void paintRollerBands(Graphics2D g) {
        for (int panel = 0; panel < 8; panel++) {
            int x = WALL_LEFT + 4 + panel * 37;
            int offset = (panel * 11) % 13;
            rect(g, new Color(224, 243, 201, 9), x, WALL_TOP + offset, 19, 67 - offset);
            rect(g, new Color(31, 40, 44, 13), x + 19, WALL_TOP + 3 + offset, 1, 58 - offset);
            rect(g, new Color(31, 40, 44, 8), x + 20, WALL_TOP + 9 + offset, 2, 48 - offset);
        }
        for (int y = 61; y < WALL_BOTTOM - 4; y += 17) {
            for (int x = WALL_LEFT + 11 + y % 14; x < WALL_RIGHT - 34; x += 51) {
                rect(g, new Color(31, 30, 39, 13), x, y, 28, 1);
                rect(g, new Color(234, 237, 200, 14), x + 1, y + 1, 24, 1);
                rect(g, new Color(31, 30, 39, 10), x + 27, y + 1, 1, 9);
            }
        }
    }

    private static void drawSideRail(Graphics2D g, int x, boolean reverse) {
        String[] rail = {
            "0101232100", "0112232110", "0102232100", "0102232100", "0102232100", "0112232100",
            "0112232100", "0102232100", "0101232100", "0102232100", "0102232100", "0101232100"
        };
        Graphics2D clipped = (Graphics2D) g.create();
        clipped.clipRect(x, WALL_TOP, 10, WALL_BOTTOM - WALL_TOP - 1);
        for (int y = WALL_TOP; y < WALL_BOTTOM; y += rail.length) {
            drawMap(clipped, rail, WOOD, x, y, reverse);
        }
        clipped.dispose();
    }

    private static void drawSheen(Graphics2D g, int index, double dryPercent, double time) {
        double wetness = Math.max(0, 1 - dryPercent / 100.0);
        if (wetness <= 0) {
            return;
        }
        Graphics2D sheen = (Graphics2D) g.create();
        sheen.clipRect(WALL_LEFT, WALL_TOP, WALL_RIGHT - WALL_LEFT, WALL_BOTTOM - WALL_TOP);
        Color highlight = paletteAccent(index);
        Color bandCenter = alpha(highlight, (int) (14 * wetness));
        Color bandEdge = alpha(highlight, (int) (8 * wetness));
        Color bandGlint = alpha(highlight, (int) (32 * wetness));
        int move = (int) (time * 12) % 96;
        for (int y = WALL_TOP + 2; y < WALL_BOTTOM; y += 2) {
            int slant = (WALL_BOTTOM - y) / 2;
            for (int band = -1; band < 4; band++) {
                int x = band * 96 + move + slant;
                rect(sheen, bandCenter, x, y, 12, 2);
                rect(sheen, bandEdge, x + 12, y, 7, 2);
                if ((y + band * 2) % 8 == 0) {
                    rect(sheen, bandGlint, x + 10, y, 1, 1);
                }
            }
        }
        sheen.dispose();

        for (int spark = 0; spark < 6; spark++) {
            int x = 23 + (spark * 53) % 271;
            int y = 49 + (spark * 19) % 54;
            double glimmer = Math.pow(Math.max(0, Math.sin(time * 1.9 + spark * 2.14)), 7);
            int opacity = (int) (62 * wetness * glimmer);
            rect(g, alpha(highlight, opacity), x - 1, y, 3, 1);
            rect(g, alpha(highlight, opacity), x, y - 1, 1, 3);
        }
    }

    static void drawFan(Graphics2D g, int x, int y, double time, int level) {
        rect(g, new Color(19, 20, 28, 100), x + 3, y + 22, 20, 2);
        drawMap(g, FAN, FAN_COLORS, x + 1, y, false);
        int frame = (int) (time * (10 + Math.min(10, level * 2))) % FAN_BLADES.length;
        drawMap(g, FAN_BLADES[frame], FAN_COLORS, x + 6, y + 4, false);
        rect(g, FAN_COLORS[0], x + 10, y + 8, 3, 3);
        rect(g, FAN_COLORS[4], x + 11, y + 9, 1, 1);
        rect(g, new Color(0xe4aa66), x + 17, y + 21, 1, 1);
    }

    static void drawLamp(Graphics2D g, int x, int y, double time, int level) {
        int height = Math.max(1, WALL_BOTTOM - y - 13);
        int pulse = (int) (Math.sin(time * 3) * 2);
        Color halo = new Color(255, 190, 92, 19 + Math.min(12, level * 2) + pulse);
        Color core = new Color(255, 210, 122, 17);
        for (int row = 0; row < height; row += 2) {
            int span = 12 + row / 3;
            rect(g, halo, x + 12 - span, y + 13 + row, span * 2 + 1, Math.min(2, height - row));
            rect(g, core, x + 13 - span * 2 / 3, y + 13 + row, span * 4 / 3, Math.min(2, height - row));
        }
        drawMap(g, LAMP, LAMP_COLORS, x, y, false);
        rect(g, new Color(0xfff0ac), x + 6, y + 13, 12, 1);
    }

    static void drawZapper(Graphics2D g, int x, int y, double time, int level) {
        rect(g, new Color(176, 152, 255, 25 + Math.min(16, level * 3)), x - 2, y, 19, 16);
        drawMap(g, ZAPPER, ZAPPER_COLORS, x, y, false);
        if (Math.sin(time * 4) > -0.1) {
            rect(g, new Color(0xbbe9b3), x + 5, y + 12, 1, 1);
        }
    }

    static void drawDehumidifier(Graphics2D g, int x, int y, double time, int level) {
        rect(g, new Color(19, 20, 28, 100), x, y + 17, 23, 2);
        drawMap(g, DEHUMIDIFIER, DEHUMIDIFIER_COLORS, x, y, false);
        for (int vapor = 0; vapor < 3; vapor++) {
            int lift = (int) (time * (9 + Math.min(level, 6)) + vapor * 3) % 9;
            int drift = (int) (Math.sin(time * 2 + vapor) * 2);
            rect(g, new Color(195, 238, 207, 100 - lift * 10), x + 6 + vapor * 5 + drift, y - lift, 2, 1);
        }
    }

    static void drawFly(Graphics2D g, int x, int y, boolean gnat, boolean stuck, double time) {
        int frame = stuck ? 0 : (int) (time * (gnat ? 22 : 15)) % 2;
        if (gnat) {
            drawMap(g, GNAT, FLY_COLORS, x - 3, y - 2 + frame, frame == 1);
        } else {
            drawMap(g, FLY_FRAMES[frame], FLY_COLORS, x - 5, y - 4, false);
        }
    }

    static void drawHorsefly(Graphics2D g, int x, int y, boolean stuck, double time, boolean flash) {
        int frame = stuck ? 1 : (int) (time * 18) % 2;
        Color[] palette = flash ? HORSEFLY_HIT : HORSEFLY_COLORS;
        drawMap(g, HORSEFLY_WINGS[frame], palette, x - 11, y - 8, false);
        drawMap(g, HORSEFLY, palette, x - 7, y - 6, false);
        rect(g, palette[3], x - 4, y, 1, 1);
        rect(g, palette[3], x + 2, y, 1, 1);
    }

    static void drawHand(Graphics2D g, int x, int y, int direction) {
        boolean reverse = direction < 0;
        drawMap(g, HAND, HAND_COLORS, reverse ? x : x - 31, y - 5, reverse);
        rect(g, new Color(0x7b515d), reverse ? x + 22 : x - 22, y - 3, 1, 8);
    }

    static void drawKevinHand(Graphics2D g, int tipX, int y, int direction, boolean flash) {
        boolean reverse = direction < 0;
        int x = reverse ? tipX : tipX - (KEVIN_HAND[0].length() - 1) * 2;
        drawMap(g, KEVIN_HAND, flash ? KEVIN_HIT : KEVIN_COLORS, x, y - 8, reverse, 2);
    }

    static void drawHotAir(Graphics2D g, int x, int y, double time) {
        for (int gust = 0; gust < 5; gust++) {
            double phase = time * 2.7 + gust * 0.2;
            double spread = phase - Math.floor(phase);
            double angle = gust * Math.PI * 0.4 + time * 3.5;
            int dx = (int) Math.round(Math.cos(angle) * (3 + spread * 13));
            int dy = (int) Math.round(Math.sin(angle) * (3 + spread * 13));
            int opacity = (int) (220 * (1 - spread));
            rect(g, new Color(229, 109, 69, opacity), x + dx - 1, y + dy, 5, 2);
            rect(g, new Color(255, 213, 126, opacity), x + dx, y + dy, 3, 1);
            rect(g, new Color(255, 190, 116, opacity / 2), x + dx + 5, y + dy - 1, 2, 1);
        }
        rect(g, new Color(255, 150, 83, 75), x - 3, y - 3, 7, 7);
        rect(g, new Color(255, 228, 145, 210), x - 2, y - 2, 4, 4);
    }

    static void drawBrush(Graphics2D g, int x, int y) {
        rect(g, new Color(31, 33, 44, 155), x - 1, y - 1, 4, 4);
        drawMap(g, BRUSH, BRUSH_COLORS, x, y, false);
    }

    static void drawUpgradeIcon(Graphics2D g, int index, int x, int y, boolean active) {
        drawMap(g, ICONS[index], active ? ICON_COLORS[index] : ICON_DISABLED, x, y, false);
    }

    static void drawNarratorPortrait(Graphics2D g, int x, int y, double time, boolean speaking) {
        drawMap(g, NARRATOR_FACE, NARRATOR_COLORS, x, y, false);
        if (speaking && (int) (time * 11) % 3 != 0) {
            rect(g, NARRATOR_COLORS[0], x + 6, y + 12, 3, 1);
        }
    }

    static void drawCutscene(Graphics2D g, int panel, double seconds) {
        rect(g, STORY_INK, 0, 0, 320, 180);
        drawRoom(g, 0, 4 + panel * 12, seconds);
        if (panel == 0) {
            drawBucket(g, 145, 93);
            if (seconds >= 0.32) {
                drawStorySpotlight(g, 162, 0, 175);
                drawStoryLight(g, 162, seconds);
            } else {
                rect(g, new Color(16, 15, 25, 222), 0, ROOM_TOP, 320, ROOM_BOTTOM - ROOM_TOP + 1);
            }
        } else if (panel == 1) {
            drawStorySpotlight(g, 151, 14, 140);
            drawStoryLight(g, 151, seconds);
            drawBucket(g, 207, 96);
            rect(g, new Color(22, 20, 27, 175), 121, 123, 77, 3);
            drawMap(g, CHAIR, CHAIR_COLORS, 133, 76, false, 2);
            drawMap(g, BRUSH, BRUSH_COLORS, 111, 109, false);
        } else {
            drawStorySpotlight(g, 187, 8, 147);
            drawStoryLight(g, 187, seconds);
            drawBucket(g, 110, 93);
            drawFlyImpact(g, seconds);
        }
        rect(g, new Color(18, 19, 27, 105), 0, 130, 320, 3);
        rect(g, new Color(0x342936), 15, 134, 290, 1);
    }

    private static void drawBucket(Graphics2D g, int x, int y) {
        rect(g, new Color(22, 20, 27, 175), x - 4, y + 26, 41, 3);
        drawMap(g, BUCKET, BUCKET_COLORS, x, y, false, 2);
    }

    private static void drawStorySpotlight(Graphics2D g, int center, int dim, int shadow) {
        rect(g, new Color(16, 15, 25, dim), 0, ROOM_TOP, 320, ROOM_BOTTOM - ROOM_TOP + 1);
        Color edge = new Color(15, 14, 24, shadow);
        Color fringe = new Color(15, 14, 24, shadow / 4);
        for (int y = ROOM_TOP; y <= ROOM_BOTTOM; y += 2) {
            int radius = 17 + (y - ROOM_TOP) * 13 / 10;
            rect(g, edge, 0, y, center - radius, 2);
            rect(g, edge, center + radius, y, 320 - center - radius, 2);
            rect(g, fringe, center - radius, y, 9, 2);
            rect(g, fringe, center + radius - 9, y, 9, 2);
        }
    }

    private static void drawStoryLight(Graphics2D g, int center, double seconds) {
        Color amber = new Color(255, 198, 112, 13);
        for (int y = WALL_TOP; y < WALL_BOTTOM; y += 2) {
            int half = 15 + (y - WALL_TOP) * 7 / 8;
            rect(g, amber, center - half, y, half * 2, 2);
        }
        drawMap(g, LAMP, LAMP_COLORS, center - 12, 24, false);
        for (int dust = 0; dust < 10; dust++) {
            int y = 47 + (int) ((dust * 17 + seconds * 5) % 60);
            int x = center + (dust - 5) * 8 + (int) (Math.sin(seconds * 1.8 + dust) * 5);
            int brightness = 75 + (int) (Math.sin(seconds + dust) * 35);
            rect(g, new Color(245, 218, 164, brightness), x, y, dust % 3 == 0 ? 2 : 1, 1);
        }
    }

    private static void drawFlyImpact(Graphics2D g, double seconds) {
        int hitX = 202;
        int hitY = 76;
        double flight = seconds / 0.65;
        if (flight < 1) {
            int x = (int) (-14 + (hitX + 14) * flight);
            int y = (int) (hitY + Math.sin(flight * Math.PI * 4) * (17 - flight * 9));
            rect(g, new Color(197, 183, 157, 115), x - 23, y + 4, 13, 1);
            rect(g, new Color(197, 183, 157, 85), x - 30, y + 1, 8, 1);
            int frame = (int) (seconds * 20) % 2;
            drawMap(g, FLY_FRAMES[frame], FLY_COLORS, x - 11, y - 8, false, 2);
            return;
        }
        drawMap(g, SPLAT, SPLAT_COLORS, hitX - 16, hitY - 12, false, 2);
        double after = seconds - 0.65;
        if (after < 0.45) {
            int fade = (int) (255 * (1 - after / 0.45));
            Color glow = new Color(255, 226, 165, fade);
            int travel = (int) (after * 84);
            for (int ray = 0; ray < 8; ray++) {
                double angle = ray * Math.PI / 4;
                int x = hitX + (int) (Math.cos(angle) * (9 + travel));
                int y = hitY + (int) (Math.sin(angle) * (6 + travel / 2));
                rect(g, glow, x, y, ray % 2 == 0 ? 5 : 3, 2);
            }
            rect(g, glow, hitX - 8, hitY, 16, 2);
            rect(g, glow, hitX - 1, hitY - 7, 2, 16);
        }
    }

    static void drawEnding(Graphics2D g, int variant, double seconds) {
        switch (variant) {
            case 0 -> drawDepositEnding(g, seconds);
            case 1 -> drawMuseumEnding(g, seconds);
            case 2 -> drawSunsetEnding(g, seconds);
            default -> throw new IllegalArgumentException("Unknown ending: " + variant);
        }
    }

    private static void drawDepositEnding(Graphics2D g, double seconds) {
        int shake = (int) Math.round(Math.sin(seconds * 13) * 3);
        drawNarrator(g, 29, 63, shake, false, 0);
        rect(g, new Color(22, 20, 27, 140), 229, 123, 58, 3);
        drawMap(g, LANDLORD_BODY, LANDLORD_COLORS, 245, 85, true, 2);
        drawMap(g, LANDLORD_FACE, LANDLORD_COLORS, 246, 61, true, 2);
        int reach = Math.min(13, (int) (seconds * 25));
        rect(g, LANDLORD_COLORS[0], 249 - reach, 96, 13 + reach, 11);
        rect(g, LANDLORD_COLORS[5], 249 - reach, 97, 13 + reach, 9);
        rect(g, LANDLORD_COLORS[3], 245 - reach, 98, 7, 7);
        drawMap(g, CASH, CASH_COLORS, 226 - reach, 94, false, 2);
    }

    private static void drawMuseumEnding(Graphics2D g, double seconds) {
        Color gilt = new Color(0xbb8c5f);
        Color gildedLight = new Color(0xf0c48e);
        Color umber = new Color(0x493040);
        rect(g, umber, 32, 55, 54, 40);
        rect(g, gilt, 32, 55, 52, 39);
        rect(g, gildedLight, 33, 56, 48, 1);
        rect(g, umber, 35, 58, 46, 32);
        rect(g, WALL_TOP_COLORS[0], 37, 60, 42, 28);
        rect(g, new Color(0xa48672), 40, 63, 12, 21);
        rect(g, new Color(0xb2977d), 44, 62, 4, 24);
        rect(g, WALL_BOTTOM_COLORS[0], 52, 64, 1, 19);
        rect(g, gilt, 48, 98, 21, 5);
        rect(g, gildedLight, 50, 99, 12, 1);
        drawNarrator(g, 251, 60 + (int) (Math.sin(seconds * 2) * 2), 0, true, 0);
        drawVelvetRope(g, 22, 93);
        drawVelvetRope(g, 230, 300);
    }

    private static void drawVelvetRope(Graphics2D g, int left, int right) {
        Color velvet = new Color(0x552d47);
        Color ropeLight = new Color(0xaa5069);
        for (int x = left; x < right; x++) {
            double across = (x - left) / (double) (right - left);
            int sag = (int) (Math.sin(across * Math.PI) * 10);
            rect(g, velvet, x, 104 + sag, 1, 4);
            rect(g, ropeLight, x, 105 + sag, 1, 1);
        }
        for (int x : new int[] {left, right}) {
            rect(g, new Color(0x4a313e), x - 4, 121, 9, 3);
            rect(g, new Color(0x986247), x - 1, 101, 3, 20);
            rect(g, new Color(0xe0ae73), x - 1, 101, 1, 20);
            rect(g, new Color(0xd0945e), x - 2, 98, 5, 4);
            rect(g, new Color(0xffd7a6), x - 1, 98, 3, 1);
        }
    }

    private static void drawSunsetEnding(Graphics2D g, double seconds) {
        rect(g, new Color(25, 22, 35, 160), 0, ROOM_TOP, 320, ROOM_BOTTOM - ROOM_TOP + 1);
        rect(g, new Color(0x462d45), 10, 39, 104, 78);
        rect(g, new Color(0x986071), 15, 42, 94, 72);
        rect(g, new Color(0xbc7c7a), 15, 55, 94, 57);
        rect(g, new Color(0xd8907e), 15, 70, 94, 42);
        rect(g, new Color(0xe9a882), 15, 83, 94, 29);
        Color sun = new Color(0xffd39b);
        for (int row = -13; row <= 13; row++) {
            int span = (int) Math.sqrt(14 * 14 - row * row);
            rect(g, sun, 63 - span, 75 + row, span * 2, 1);
        }
        rect(g, new Color(0xe9a882), 38, 81, 45, 2);
        rect(g, new Color(0xdb927f), 31, 87, 62, 2);
        Color ridgeLight = new Color(0x80516b);
        Color ridgeDark = new Color(0x513d5a);
        for (int x = 15; x < 109; x++) {
            int ridge = (int) (Math.sin(x * 0.12) * 4 + Math.cos(x * 0.26) * 3);
            rect(g, ridgeLight, x, 96 + ridge, 1, 18 - ridge);
            rect(g, ridgeDark, x, 103 - ridge, 1, 11 + ridge);
        }
        rect(g, new Color(0x382d43), 15, 111, 94, 6);
        Color sunsetSpill = new Color(0x5e4050);
        for (int row = 0; row < 12; row++) {
            rect(g, sunsetSpill, 12 - row, 117 + row, 101 + row * 4, 1);
        }

        double walk = Math.max(0, seconds - 0.95);
        int x = Math.max(-43, 195 - (int) (walk * 38));
        int step = walk > 0 ? (int) Math.round(Math.sin(walk * 16) * 2) : 0;
        drawNarrator(g, x, 60 - Math.abs(step), 0, walk > 0, step);
        int reach = Math.min(21, (int) (seconds * 45));
        if (seconds < 1.12) {
            rect(g, NARRATOR_CLOTHES[0], 225, 92, reach + 2, 11);
            rect(g, NARRATOR_CLOTHES[5], 225, 93, reach, 8);
            rect(g, NARRATOR_CLOTHES[4], 225 + reach, 93, 5, 7);
        }
        int pass = Math.min(39, (int) (Math.max(0, seconds - 0.55) * 48));
        int micX = 226 + reach + pass;
        if (seconds > 0.55) {
            int handY = 99 + pass / 9;
            rect(g, LANDLORD_COLORS[0], micX + 7, handY, 312 - micX, 8);
            rect(g, LANDLORD_COLORS[3], micX + 4, handY + 1, 11, 6);
            rect(g, LANDLORD_COLORS[5], micX + 14, handY + 1, 298 - micX, 6);
        }
        drawMap(g, MIC, MIC_COLORS, micX, 86 + pass / 8, false, 2);
    }

    private static void drawNarrator(Graphics2D g, int x, int y, int headShift, boolean reverse, int step) {
        rect(g, new Color(21, 18, 26, 130), x - 3, y + 61, 46, 3);
        if (step == 0) {
            drawMap(g, NARRATOR_BODY, NARRATOR_CLOTHES, x, y + 22, reverse, 2);
        } else {
            Graphics2D torso = (Graphics2D) g.create();
            torso.clipRect(x, y + 22, 40, 26);
            drawMap(torso, NARRATOR_BODY, NARRATOR_CLOTHES, x, y + 22, reverse, 2);
            torso.dispose();
            for (int foot = 0; foot < 2; foot++) {
                int reach = foot == 0 ? step : -step;
                int kneeX = x + 12 + foot * 8;
                int footX = kneeX + reach * 2;
                int footY = y + 57 + Math.max(0, reach);
                rect(g, NARRATOR_CLOTHES[0], kneeX, y + 48, 8, 8);
                rect(g, NARRATOR_CLOTHES[8], kneeX + 2, y + 48, 4, 7);
                rect(g, NARRATOR_CLOTHES[0], footX, y + 53, 7, footY - y - 51);
                rect(g, NARRATOR_CLOTHES[8], footX + 2, y + 54, 3, footY - y - 52);
                rect(g, NARRATOR_CLOTHES[0], footX - 3, footY + 2, 10, 3);
                rect(g, NARRATOR_CLOTHES[1], footX - 2, footY + 2, 6, 1);
            }
        }
        drawMap(g, NARRATOR_FACE, NARRATOR_COLORS, x + 4 + headShift, y, reverse, 2);
    }

    private static void drawMap(Graphics2D g, String[] map, Color[] palette, int x, int y, boolean reverse) {
        drawMap(g, map, palette, x, y, reverse, 1);
    }

    private static void drawMap(Graphics2D g, String[] map, Color[] palette, int x, int y, boolean reverse, int scale) {
        for (int row = 0; row < map.length; row++) {
            String pixels = map[row];
            for (int col = 0; col < pixels.length(); col++) {
                int mapped = Character.digit(pixels.charAt(col), 16);
                if (mapped >= 0) {
                    int px = reverse ? pixels.length() - 1 - col : col;
                    rect(g, palette[mapped], x + px * scale, y + row * scale, scale, scale);
                }
            }
        }
    }

    private static Color[] colors(int... values) {
        Color[] palette = new Color[values.length];
        for (int i = 0; i < values.length; i++) {
            palette[i] = new Color(values[i]);
        }
        return palette;
    }

    private static Color mix(Color a, Color b, double amount) {
        return new Color(
            (int) (a.getRed() + (b.getRed() - a.getRed()) * amount),
            (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * amount),
            (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * amount)
        );
    }

    private static Color alpha(Color source, int amount) {
        return new Color(source.getRed(), source.getGreen(), source.getBlue(), amount);
    }

    private static void rect(Graphics2D g, Color color, int x, int y, int width, int height) {
        g.setColor(color);
        g.fillRect(x, y, width, height);
    }
}
