import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.MouseInputAdapter;

final class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    static final int WIDTH = 320;
    static final int HEIGHT = 180;
    static final int SCALE = 4;
    private static final double STEP = 1.0 / 60;
    private static final Rectangle TITLE_BUTTON = new Rectangle(75, 102, 82, 16);
    private static final Rectangle TROPHIES_BUTTON = new Rectangle(165, 102, 80, 16);
    private static final Rectangle SKIP_BUTTON = new Rectangle(266, 5, 47, 14);
    private static final Rectangle BACK_BUTTON = new Rectangle(119, 152, 82, 16);
    private static final Rectangle RESUME_BUTTON = new Rectangle(107, 105, 106, 16);
    private static final Rectangle RESULT_BUTTON = new Rectangle(76, 159, 112, 15);
    private static final Rectangle RESULT_TITLE = new Rectangle(196, 159, 48, 15);
    private static final int CARD_LEFT = 6;
    private static final int CARD_STRIDE = 62;
    private static final int CARD_TOP = 142;
    private static final int CARD_W = 60;
    private static final int CARD_H = 27;
    private static final Color INK = new Color(15, 21, 29);
    private static final Color DEEP = new Color(20, 29, 38);
    private static final Color PANEL = new Color(25, 38, 49);
    private static final Color RULE = new Color(54, 73, 80);
    private static final Color PAPER = new Color(249, 238, 208);
    private static final Color MUTED = new Color(158, 181, 180);
    private static final Color MINT = new Color(168, 224, 181);
    private static final Color GOLD = new Color(249, 194, 112);
    private static final Color RUST = new Color(255, 150, 137);
    private static final Color SHADOW = new Color(9, 16, 23, 130);
    private static final Color SCRIM = new Color(9, 15, 23, 100);

    private final BufferedImage canvas = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
    private final GameState game = new GameState(!GraphicsEnvironment.isHeadless());
    private final Timer clock = new Timer(8, event -> tick());
    private final Set<Integer> keysDown = new HashSet<>();
    private final Cursor clearCursor;

    private long previousTime;
    private double lag;
    private double uiTime;
    private int mouseX = -1;
    private int mouseY = -1;
    private boolean brushing;

    GamePanel() {
        setPreferredSize(new Dimension(WIDTH * SCALE, HEIGHT * SCALE));
        setBackground(INK);
        clearCursor = makeClearCursor();
        installKeys();
        installMouse();
        renderFrame();
    }

    private Cursor makeClearCursor() {
        if (GraphicsEnvironment.isHeadless()) {
            return Cursor.getDefaultCursor();
        }
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        Dimension size = toolkit.getBestCursorSize(16, 16);
        if (size.width <= 0 || size.height <= 0) {
            return Cursor.getDefaultCursor();
        }
        BufferedImage transparent = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
        return toolkit.createCustomCursor(transparent, new Point(0, 0), "Paintbrush hotspot");
    }

    void start() {
        previousTime = System.nanoTime();
        lag = 0;
        clock.start();
    }

    void clearInput() {
        keysDown.clear();
        brushing = false;
        game.pointAt(-1, -1);
    }

    void close() {
        clock.stop();
        game.audio.close();
    }

    private void tick() {
        long now = System.nanoTime();
        lag += Math.min(0.05, (now - previousTime) * 1e-9);
        previousTime = now;
        boolean stepped = false;
        while (lag >= STEP) {
            if (brushing && game.interacting() && inRoom(mouseX, mouseY)) {
                game.entities.interact(mouseX, mouseY, false, game);
            }
            game.update(STEP);
            uiTime += STEP;
            lag -= STEP;
            stepped = true;
        }
        if (stepped) {
            renderFrame();
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(canvas, 0, 0, getWidth(), getHeight(), null);
        } finally {
            g.dispose();
        }
    }

    private void installKeys() {
        bind(KeyEvent.VK_M, game.audio::toggleMuted);
        bind(KeyEvent.VK_P, this::pause);
        bind(KeyEvent.VK_ESCAPE, this::escape);
        bind(KeyEvent.VK_R, () -> {
            brushing = false;
            game.quickRestart();
        });
        bind(KeyEvent.VK_ENTER, this::activate);
        bind(KeyEvent.VK_SPACE, () -> {
            if (game.active()) {
                game.activateHairdryer();
            } else {
                activate();
            }
        });
    }

    private void escape() {
        switch (game.screen) {
            case TROPHIES, VICTORY, GAME_OVER, PRESTIGE -> game.goToTitle();
            case CUTSCENE -> game.skipCutscene();
            case PLAYING, TUTORIAL -> pause();
            default -> { }
        }
    }

    private void pause() {
        brushing = false;
        game.togglePause();
    }

    private void activate() {
        brushing = false;
        game.primaryAction();
    }

    private void bind(int key, Runnable action) {
        String down = "press-" + key;
        String up = "release-" + key;
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0, false), down);
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0, true), up);
        getActionMap().put(down, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (keysDown.add(key)) {
                    action.run();
                }
            }
        });
        getActionMap().put(up, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                keysDown.remove(key);
            }
        });
    }

    private void installMouse() {
        MouseInputAdapter mouse = new MouseInputAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                cursorAt(event);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                mouseX = -1;
                mouseY = -1;
                game.pointAt(-1, -1);
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                cursorAt(event);
            }

            @Override
            public void mousePressed(MouseEvent event) {
                cursorAt(event);
                if (!SwingUtilities.isLeftMouseButton(event)) {
                    return;
                }
                clickAt();
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                int fromX = mouseX;
                int fromY = mouseY;
                cursorAt(event);
                if (brushing && game.interacting() && mouseX >= 0) {
                    sweep(fromX, fromY);
                }
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                cursorAt(event);
                if (SwingUtilities.isLeftMouseButton(event)) {
                    brushing = false;
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        setCursor(clearCursor);
    }

    private void clickAt() {
        if (game.paused) {
            if (hovering(RESUME_BUTTON)) {
                activate();
            }
            return;
        }
        switch (game.screen) {
            case TITLE -> {
                if (hovering(TITLE_BUTTON)) {
                    activate();
                } else if (hovering(TROPHIES_BUTTON)) {
                    game.showTrophies();
                }
            }
            case TROPHIES -> {
                if (hovering(BACK_BUTTON)) {
                    game.goToTitle();
                }
            }
            case CUTSCENE -> {
                if (hovering(SKIP_BUTTON)) {
                    game.skipCutscene();
                } else {
                    activate();
                }
            }
            case VICTORY, GAME_OVER, PRESTIGE -> {
                if (hovering(RESULT_BUTTON)) {
                    activate();
                } else if (hovering(RESULT_TITLE)) {
                    game.goToTitle();
                }
            }
            case PLAYING, TUTORIAL -> {
                game.registerClick();
                int card = cardAt(mouseX, mouseY);
                if (card >= 0) {
                    game.buy(Upgrade.ALL[card]);
                } else if (inRoom(mouseX, mouseY)) {
                    brushing = true;
                    game.entities.interact(mouseX, mouseY, true, game);
                }
            }
        }
    }

    private boolean hovering(Rectangle rect) {
        return rect.contains(mouseX, mouseY);
    }

    private void cursorAt(MouseEvent event) {
        // JPanel coordinates begin inside the frame borders and title bar.
        int x = event.getX();
        int y = event.getY();
        if (x < 0 || y < 0 || x >= getWidth() || y >= getHeight()) {
            mouseX = -1;
            mouseY = -1;
        } else {
            mouseX = x * WIDTH / getWidth();
            mouseY = y * HEIGHT / getHeight();
        }
        game.pointAt(mouseX, mouseY);
    }

    private void sweep(int fromX, int fromY) {
        if (fromX < 0) {
            fromX = mouseX;
            fromY = mouseY;
        }
        int dx = mouseX - fromX;
        int dy = mouseY - fromY;
        int samples = Math.max(1, Math.max(Math.abs(dx), Math.abs(dy)));
        for (int i = 1; i <= samples; i++) {
            int x = fromX + dx * i / samples;
            int y = fromY + dy * i / samples;
            if (inRoom(x, y)) {
                game.entities.interact(x, y, false, game);
            }
        }
    }

    private boolean inRoom(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 30 && y < 132;
    }

    private int cardAt(int x, int y) {
        if (x < CARD_LEFT || y < CARD_TOP || y >= CARD_TOP + CARD_H) {
            return -1;
        }
        int offset = x - CARD_LEFT;
        int index = offset / CARD_STRIDE;
        return index < Upgrade.ALL.length && offset % CARD_STRIDE < CARD_W ? index : -1;
    }

    private void renderFrame() {
        Graphics2D g = canvas.createGraphics();
        try {
            switch (game.screen) {
                case TITLE -> {
                    PixelArt.drawRoom(g, 0, 0, uiTime);
                    drawTitleProps(g, uiTime);
                    drawTitle(g);
                }
                case TROPHIES -> drawTrophies(g);
                case CUTSCENE -> drawCutscene(g);
                case PLAYING, TUTORIAL -> drawPlay(g);
                case VICTORY, GAME_OVER, PRESTIGE -> drawResult(g);
            }
            game.achievements.drawToast(g);
            if (mouseX >= 0 && clearCursor.getType() == Cursor.CUSTOM_CURSOR) {
                PixelArt.drawBrush(g, mouseX, mouseY);
            }
        } finally {
            g.dispose();
        }
    }

    private void drawPlay(Graphics2D g) {
        double roomTime = game.screen == GameState.Screen.TUTORIAL ? game.screenTime : game.time;
        PixelArt.drawRoom(g, game.palette(), game.dry, roomTime);
        game.entities.drawWallMarks(g);
        drawDevices(g, roomTime);
        game.narrator.drawBanner(g, 56, 103, 208);
        game.entities.draw(g, game);
        if (game.active() && game.hairdryerActive > 0 && game.aimingAtWall()) {
            PixelArt.drawHotAir(g, mouseX, mouseY, roomTime);
        }
        drawHud(g);
        drawShop(g);
        if (game.paused) {
            drawPause(g);
        }
    }

    private void drawDevices(Graphics2D g, double time) {
        int lamp = game.level(Upgrade.LAMP);
        int zapper = game.level(Upgrade.ZAPPER);
        int fan = game.level(Upgrade.FAN);
        int dehumidifier = game.level(Upgrade.DEHUMIDIFIER);
        if (lamp > 0) {
            PixelArt.drawLamp(g, 143, 37, time, lamp);
        }
        if (zapper > 0) {
            PixelArt.drawZapper(g, 279, 45, time, zapper);
        }
        if (fan > 0) {
            PixelArt.drawFan(g, 25, 104, time, fan);
        }
        if (dehumidifier > 0) {
            PixelArt.drawDehumidifier(g, 266, 110, time, dehumidifier);
        }
    }

    private void drawTitleProps(Graphics2D g, double time) {
        PixelArt.drawLamp(g, 142, 35, time, 1);
        PixelArt.drawFan(g, 25, 102, time, 1);
        PixelArt.drawDehumidifier(g, 271, 109, time, 1);
        PixelArt.drawFly(g, 42 + (int) (8 * Math.sin(time * 2)), 56 + (int) (5 * Math.sin(time * 5)),
            false, false, time);
    }

    private void drawHud(Graphics2D g) {
        box(g, 0, 0, WIDTH, 30, INK);
        box(g, 0, 0, WIDTH, 21, DEEP);
        box(g, 0, 29, WIDTH, 1, RULE);
        for (int x : new int[] {58, 109, 165, 218, 253}) {
            box(g, x, 4, 1, 13, RULE);
        }
        double shownDry = Math.floor(game.dry * 10 + 1e-9) / 10;
        stat(g, "DRYING", String.format(Locale.ROOT, "%.1f%%", shownDry), 6, MINT);
        stat(g, "QUALITY", displayQuality(), 64, game.quality <= 30 ? RUST : PAPER);
        String rate = game.screen == GameState.Screen.TUTORIAL
            ? "--" : String.format(Locale.ROOT, "%.2f%%/S", game.dryingRate());
        stat(g, "RATE", rate, 115, game.entities.cloudy() ? RUST : PAPER);
        stat(g, "PATIENCE", Long.toString((long) game.patience), 171, GOLD);
        stat(g, "COAT", "#" + game.coat, 224, PAPER);
        drawHairdryerHud(g);

        int trackWidth = 177;
        box(g, 6, 23, trackWidth, 4, RULE);
        int progress = (int) (trackWidth * game.dry / 100);
        box(g, 6, 23, progress, 4, PixelArt.paletteAccent(game.palette()));
        for (int i = 1; i <= 3; i++) {
            box(g, 6 + trackWidth * i / 4, 23, 1, 4, INK);
        }
        PixelFont.small(g, game.phase().label, 190, 23, MUTED);
        PixelFont.small(g, (game.phase().ordinal() + 1) + "/4", 239, 23, MUTED);
    }

    private String displayQuality() {
        if (game.quality == 100 || game.quality == 0) {
            return (int) game.quality + "%";
        }
        double shown = Math.max(0.1, Math.floor(game.quality * 10) / 10);
        return String.format(Locale.ROOT, "%.1f%%", shown);
    }

    private void drawHairdryerHud(Graphics2D g) {
        boolean training = game.screen == GameState.Screen.TUTORIAL;
        boolean operating = game.hairdryerActive > 0;
        double remaining = operating ? game.hairdryerActive : game.hairdryerCooldown;
        Color color = training ? MUTED : operating ? GOLD : remaining > 0 ? RUST : MINT;
        PixelFont.small(g, "HAIRDRYER", 258, 3, MUTED);
        box(g, 258, 11, 9, 3, color);
        box(g, 258, 10, 5, 5, color);
        box(g, 261, 14, 2, 4, color);
        box(g, 269, 11, 1, 1, color);
        box(g, 270, 13, 2, 1, color);
        String status = training ? "LOCKED" : remaining <= 0 ? "READY"
            : (operating ? "HOT " : "CD ") + String.format(Locale.ROOT, "%.1f", remaining);
        PixelFont.small(g, status, 278, 11, color);
        double fraction = training ? 0 : operating ? remaining / GameState.HAIRDRYER_DURATION
            : 1 - remaining / GameState.HAIRDRYER_COOLDOWN;
        box(g, 258, 23, 55, 4, RULE);
        box(g, 258, 23, (int) Math.round(55 * fraction), 4, color);
    }

    private void stat(Graphics2D g, String label, String value, int x, Color color) {
        PixelFont.small(g, label, x, 3, MUTED);
        PixelFont.large(g, value, x, 11, color, 1);
    }

    private void drawShop(Graphics2D g) {
        box(g, 0, 132, WIDTH, 48, INK);
        box(g, 0, 132, WIDTH, 1, RULE);
        PixelFont.small(g, "WORKBENCH", 7, 135, GOLD);
        int hovered = game.interacting() ? cardAt(mouseX, mouseY) : -1;
        String notice = game.shopNotice();
        if (notice.isEmpty()) {
            notice = hovered >= 0 && game.screen != GameState.Screen.TUTORIAL
                ? Upgrade.ALL[hovered].effect : game.shopHint();
        }
        PixelFont.small(g, notice, 54, 135, MUTED);
        for (int i = 0; i < Upgrade.ALL.length; i++) {
            drawCard(g, Upgrade.ALL[i], CARD_LEFT + i * CARD_STRIDE, hovered == i);
        }
        box(g, 7, 171, 306, 1, RULE);
        PixelFont.small(g, "CLICK / DRAG", 7, 174, MUTED);
        PixelFont.small(g, "SPACE OVERDRIVE", 66, 174, MUTED);
        PixelFont.small(g, "P / ESC PAUSE", 149, 174, MUTED);
        PixelFont.small(g, "R RESTART", 217, 174, MUTED);
        PixelFont.small(g, game.audio.isMuted() ? "M SOUND OFF" : "M SOUND ON", 269, 174,
            game.audio.isMuted() ? RUST : MUTED);
    }

    private void drawCard(Graphics2D g, Upgrade upgrade, int x, boolean hover) {
        int level = game.level(upgrade);
        boolean available = game.canBuy(upgrade);
        Color edge = hover ? GOLD : available ? new Color(85, 128, 112) : RULE;
        if (game.screen == GameState.Screen.TUTORIAL && game.tutorialStep == GameState.TutorialStep.FAN
                && upgrade == Upgrade.FAN && (int) (game.screenTime * 4) % 2 == 0) {
            box(g, x - 1, CARD_TOP - 1, CARD_W + 2, CARD_H + 2, GOLD);
            edge = GOLD;
        }
        box(g, x, CARD_TOP, CARD_W, CARD_H, edge);
        box(g, x + 1, CARD_TOP + 1, CARD_W - 2, CARD_H - 2, hover ? PANEL : DEEP);
        PixelFont.small(g, upgrade.card, x + 4, CARD_TOP + 4, available || hover ? PAPER : MUTED);
        PixelArt.drawUpgradeIcon(g, upgrade.ordinal(), x + 4, CARD_TOP + 13, true);
        String price = level == Upgrade.MAX_LEVEL ? "MAX" : Integer.toString(upgrade.cost(level));
        int priceX = x + 21;
        if (upgrade == Upgrade.PRIMER) {
            PixelFont.small(g, "PRIMER", x + 19, CARD_TOP + 12, available || hover ? PAPER : MUTED);
            priceX = x + 45;
        }
        PixelFont.small(g, price, priceX, CARD_TOP + 12, available ? GOLD : MUTED);
        for (int pip = 0; pip < Upgrade.MAX_LEVEL; pip++) {
            box(g, x + 21 + pip * 6, CARD_TOP + 21, 4, 2, pip < level ? MINT : RULE);
        }
    }

    private void drawTitle(Graphics2D g) {
        box(g, 0, 0, WIDTH, 30, INK);
        box(g, 0, 132, WIDTH, 48, INK);
        box(g, 0, 28, WIDTH, 2, RULE);
        box(g, 0, 132, WIDTH, 1, RULE);
        box(g, 0, 30, WIDTH, 102, SCRIM);
        PixelFont.small(g, "PAINT DEFENSE", 8, 11, GOLD);
        PixelFont.small(g, game.audio.isMuted() ? "M SOUND OFF" : "M SOUND ON", 269, 11, MUTED);
        plaque(g, 46, 38, 228, 89);

        PixelFont.largeCentered(g, "DRY HARD", 162, 52, SHADOW, 4);
        PixelFont.largeCentered(g, "DRY HARD", 160, 49, GOLD, 4);
        PixelFont.smallCentered(g, "TACTICAL PAINT-WATCHING SIMULATOR", 160, 82, PAPER);
        box(g, 74, 94, 172, 1, RULE);
        button(g, TITLE_BUTTON, "START", MINT);
        button(g, TROPHIES_BUTTON, "TROPHIES", GOLD);

        PixelFont.smallCentered(g, "DRY THE WALL. PROTECT THE DEPOSIT.", 160, 144, PAPER);
        PixelFont.smallCentered(g, PixelArt.paletteName(0), 160, 159, MUTED);
    }

    private void drawCutscene(Graphics2D g) {
        int panel = game.narrator.cutscenePanel();
        PixelArt.drawCutscene(g, panel, game.narrator.panelTime());
        box(g, 0, 0, WIDTH, 23, INK);
        box(g, 0, 22, WIDTH, 1, RULE);
        PixelFont.small(g, "OPENING BRIEFING", 8, 9, GOLD);
        PixelFont.small(g, (panel + 1) + " / 3", 84, 9, PAPER);
        button(g, SKIP_BUTTON, "SKIP >", GOLD);
        game.narrator.drawCutsceneDialogue(g);
    }

    private void drawTrophies(Graphics2D g) {
        box(g, 0, 0, WIDTH, HEIGHT, INK);
        plaque(g, 20, 10, 280, 163);
        PixelFont.largeCentered(g, "TROPHIES", 160, 22, GOLD, 2);
        game.achievements.drawViewer(g);
        button(g, BACK_BUTTON, "< BACK", MINT);
    }

    private void drawPause(Graphics2D g) {
        box(g, 0, 30, WIDTH, 102, SCRIM);
        plaque(g, 69, 49, 182, 78);
        PixelFont.largeCentered(g, "PAUSED", 160, 63, PAPER, 2);
        PixelFont.smallCentered(g, "DRYING AND HAZARDS ARE ON HOLD.", 160, 88, MUTED);
        button(g, RESUME_BUTTON, "RESUME", MINT);
    }

    private void drawResult(Graphics2D g) {
        box(g, 0, 0, WIDTH, HEIGHT, INK);
        if (game.screen == GameState.Screen.VICTORY) {
            PixelArt.drawRoom(g, game.palette(), game.dry, game.time);
            game.entities.drawWallMarks(g);
            PixelArt.drawEnding(g, game.ending.ordinal(), game.screenTime);
            if (game.ending == GameState.Ending.EXISTENTIAL) {
                drawCredits(g);
            }
            String name = switch (game.ending) {
                case STANDARD -> game.quality < 15 ? "DEPOSIT DISPUTE" : "DEPOSIT RETURNED";
                case PERFECTIONIST -> "PERFECTIONIST";
                case EXISTENTIAL -> "EXISTENTIAL CRISIS";
            };
            drawResultHeading(g, name, game.ending == GameState.Ending.STANDARD
                ? "COAT CURED" : "SECRET ENDING", GOLD);
            PixelFont.small(g, displayQuality() + " QUALITY", 244, 23, PAPER);
            resultButtons(g, "FRESH COAT >", GOLD);
        } else if (game.screen == GameState.Screen.GAME_OVER) {
            PixelArt.drawRoom(g, game.palette(), game.dry, game.time);
            game.entities.drawWallMarks(g);
            box(g, 0, 30, WIDTH, 102, SCRIM);
            drawResultHeading(g, "DEPOSIT FORFEITED", "0% PAINT QUALITY", RUST);
            PixelFont.largeCentered(g, "RUINED COAT", 160, 73, PAPER, 2);
            resultButtons(g, "TRY AGAIN", RUST);
        } else {
            int next = game.nextPalette();
            Color color = PixelArt.paletteAccent(next);
            PixelArt.drawRoom(g, next, 0, game.screenTime);
            drawResultHeading(g, "FRESH COAT", "NEW GAME+", color);
            plaque(g, 82, 57, 156, 49);
            PixelFont.smallCentered(g, PixelArt.paletteName(next), 160, 69, PAPER);
            PixelFont.smallCentered(g, "+25% PATIENCE AND DRYING", 160, 88, color);
            resultButtons(g, "PAINT COAT #" + (game.coat + 1), color);
        }
        box(g, 0, 129, WIDTH, 27, INK);
        game.narrator.drawBanner(g, 7, 130, 306);
    }

    private void drawResultHeading(Graphics2D g, String title, String detail, Color color) {
        box(g, 0, 0, WIDTH, 30, INK);
        box(g, 0, 29, WIDTH, 1, RULE);
        PixelFont.largeCentered(g, title, 160, 4, color, 2);
        PixelFont.small(g, "COAT #" + game.coat, 7, 23, PAPER);
        PixelFont.smallCentered(g, detail, 160, 23, MUTED);
    }

    private void resultButtons(Graphics2D g, String caption, Color color) {
        button(g, RESULT_BUTTON, caption, color);
        button(g, RESULT_TITLE, "TITLE", MUTED);
    }

    private void drawCredits(Graphics2D g) {
        Graphics2D roller = (Graphics2D) g.create();
        try {
            roller.clipRect(79, 39, 162, 84);
            int y = 125 - (int) Math.floor(game.screenTime * 15);
            String[] lines = {
                "CREDITS", "THE PAINT", "MILDLY DEPRESSING BEIGE",
                "THE ROOMMATE", "KEVIN, UNINVITED", "THE HORSEFLY", "BARNABY, UNION",
                "THE NARRATOR", "VACANT", "THE NEW NARRATOR", "YOU"
            };
            for (int i = 0; i < lines.length; i++) {
                int row = y + i * 12;
                PixelFont.smallCentered(roller, lines[i], 161, row + 1, INK);
                PixelFont.smallCentered(roller, lines[i], 160, row, i % 2 == 0 ? GOLD : PAPER);
            }
        } finally {
            roller.dispose();
        }
    }

    private void plaque(Graphics2D g, int x, int y, int w, int h) {
        box(g, x + 3, y + 4, w, h, SHADOW);
        box(g, x + 2, y, w - 4, h, RULE);
        box(g, x, y + 2, w, h - 4, RULE);
        box(g, x + 2, y + 2, w - 4, h - 4, DEEP);
        box(g, x + 3, y + 3, w - 6, 1, PANEL);
        box(g, x + 5, y + 6, 2, 2, GOLD);
        box(g, x + w - 7, y + 6, 2, 2, GOLD);
        box(g, x + 5, y + h - 8, 2, 2, RULE);
        box(g, x + w - 7, y + h - 8, 2, 2, RULE);
    }

    private void button(Graphics2D g, Rectangle rect, String label, Color color) {
        boolean hovered = rect.contains(mouseX, mouseY);
        box(g, rect.x, rect.y + 2, rect.width, rect.height, SHADOW);
        box(g, rect.x, rect.y, rect.width, rect.height, hovered ? PAPER : color);
        box(g, rect.x + 1, rect.y + rect.height - 2, rect.width - 2, 1, new Color(14, 26, 33, 67));
        PixelFont.smallCentered(g, label, rect.x + rect.width / 2, rect.y + 5, INK);
    }

    private void box(Graphics2D g, int x, int y, int width, int height, Color color) {
        g.setColor(color);
        g.fillRect(x, y, width, height);
    }
}
