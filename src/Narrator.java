import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

final class Narrator {
    private static final String[] INTRO = {
        "Stop. Put down the mouse. You booted up a 60-FPS Java engine... to watch paint dry?",
        "There are dragons to slay and galaxies to save. Yet here you are, staring intensely at 'Mildly Depressing Beige.'",
        "Since your social calendar is clearly wide open, guard this wall. Drop to 0% quality and your landlord keeps the deposit."
    };
    private static final String[] TUTORIAL = {
        "Look, a fly just ruined your masterpiece. Click it. Use those elite gamer reflexes.",
        "Gravity is attacking! Drag your brush across that drip before it turns into a permanent 'artistic choice.'",
        "You've earned 15 'Patience.' Buy a cheap Desk Fan so we can both leave this room before next Tuesday."
    };
    private static final Color FACE = new Color(26, 39, 48);
    private static final Color PANEL = new Color(17, 26, 35);
    private static final Color BANNER = new Color(17, 26, 35, 235);
    private static final Color SHADOW = new Color(7, 13, 21, 195);
    private static final Color RULE = new Color(58, 77, 79);
    private static final Color PAPER = new Color(249, 238, 208);
    private static final Color MUTED = new Color(166, 188, 183);
    private static final Color GOLD = new Color(249, 194, 112);
    private static final double CHAR_DELAY = 0.023;
    private static final double QUIP_HOLD = 2.8;
    private static final double QUIP_FADE = 0.55;
    private static final double FOLLOW_UP_HOLD = 2.5;
    private static final double SPLAT_TIME = 0.65;
    private static final int BANNER_HEIGHT = 28;

    private final SoundFX audio;
    private String line = "";
    private String queuedQuip;
    private String nextLine;
    private int shown;
    private int words;
    private double revealTime;
    private double nextDelay;
    private double holdTime;
    private double portraitTime;
    private double panelTime;
    private int panel;
    private boolean cutscene;
    private boolean splatPlayed;
    private boolean pinned;
    private int wrappedColumns;
    private final List<Row> rows = new ArrayList<>(3);

    Narrator(SoundFX audio) {
        this.audio = audio;
    }

    void startCutscene() {
        clear();
        cutscene = true;
        startPanel(0);
    }

    boolean advanceCutscene() {
        if (!cutscene) {
            return false;
        }
        if (typing()) {
            shown = line.length();
            holdTime = 0;
            return false;
        }
        if (panel == INTRO.length - 1) {
            playSplat();
            clear();
            return true;
        }
        startPanel(panel + 1);
        return false;
    }

    int cutscenePanel() {
        return panel;
    }

    double panelTime() {
        return panelTime;
    }

    void tutorial(int step) {
        say(TUTORIAL[step]);
    }

    void say(String text) {
        queuedQuip = null;
        nextLine = null;
        startLine(text);
    }

    void quip(String text) {
        if (line.isEmpty()) {
            startLine(text);
        } else if (!line.equals(text)) {
            queuedQuip = text;
        }
    }

    void followUp(String text) {
        if (line.isEmpty()) {
            startLine(text);
        } else {
            nextLine = text;
        }
    }

    void clear() {
        cutscene = false;
        pinned = false;
        panel = 0;
        panelTime = 0;
        portraitTime = 0;
        splatPlayed = false;
        say("");
    }

    void update(double dt, boolean keepVisible) {
        pinned = keepVisible;
        portraitTime += dt;
        if (cutscene) {
            panelTime += dt;
            if (panel == INTRO.length - 1 && panelTime >= SPLAT_TIME) {
                playSplat();
            }
        }
        if (typing()) {
            revealTime += dt;
            while (typing() && revealTime >= nextDelay) {
                revealTime -= nextDelay;
                revealCharacter();
            }
        } else if (!line.isEmpty() && !cutscene) {
            holdTime += dt;
            if (nextLine != null && holdTime >= FOLLOW_UP_HOLD) {
                String followUp = nextLine;
                nextLine = null;
                startLine(followUp);
            } else if (nextLine == null && !pinned && holdTime >= QUIP_HOLD + QUIP_FADE) {
                String waiting = queuedQuip;
                queuedQuip = null;
                startLine(waiting == null ? "" : waiting);
            }
        }
    }

    void drawCutsceneDialogue(Graphics2D g) {
        g.setColor(PANEL);
        g.fillRect(0, 123, 320, 57);
        g.setColor(GOLD);
        g.fillRect(0, 123, 320, 1);
        g.setColor(RULE);
        g.fillRect(0, 124, 320, 1);
        g.fillRect(41, 165, 265, 1);
        g.setColor(FACE);
        g.fillRect(11, 132, 23, 25);
        g.setColor(RULE);
        g.drawRect(11, 132, 22, 24);
        PixelArt.drawNarratorPortrait(g, 14, 135, portraitTime, typing());

        PixelFont.large(g, "NARRATOR", 42, 131, GOLD, 1);
        drawRows(g, 42, 145, 264, 7, 3);
        String control = typing() ? "SPACE / CLICK TO REVEAL" : panel == INTRO.length - 1
                ? "SPACE / CLICK TO BEGIN" : "SPACE / CLICK TO CONTINUE";
        PixelFont.small(g, control, 307 - control.length() * 4, 170, MUTED);
    }

    void drawBanner(Graphics2D g, int x, int y, int width) {
        if (line.isEmpty() || width < 41) {
            return;
        }
        float opacity = pinned ? 1f : (float) Math.max(0, Math.min(1, 1 - (holdTime - QUIP_HOLD) / QUIP_FADE));
        Graphics2D overlay = (Graphics2D) g.create();
        try {
            overlay.setComposite(AlphaComposite.SrcOver.derive(opacity));
            overlay.setColor(SHADOW);
            overlay.fillRect(x + 1, y + 1, width - 1, BANNER_HEIGHT - 1);
            overlay.setColor(BANNER);
            overlay.fillRect(x, y, width - 1, BANNER_HEIGHT - 1);
            overlay.setColor(RULE);
            overlay.drawRect(x, y, width - 2, BANNER_HEIGHT - 2);
            overlay.setColor(GOLD);
            overlay.fillRect(x + 1, y + 1, 2, BANNER_HEIGHT - 3);
            overlay.setColor(FACE);
            overlay.fillRect(x + 5, y + 3, 21, 21);
            PixelArt.drawNarratorPortrait(overlay, x + 7, y + 5, portraitTime, typing());

            PixelFont.small(overlay, "NARRATOR", x + 31, y + 3, GOLD);
            int bodyWidth = width - 36;
            wrap(bodyWidth / 4);
            int spacing = rows.size() > 2 ? 6 : 7;
            int top = rows.size() > 2 ? y + 9 : y + 11;
            drawRows(overlay, x + 31, top, bodyWidth, spacing, 3);
        } finally {
            overlay.dispose();
        }
    }

    private void startPanel(int nextPanel) {
        panel = nextPanel;
        panelTime = 0;
        startLine(INTRO[panel]);
    }

    private void startLine(String text) {
        line = text;
        shown = 0;
        words = 0;
        revealTime = 0;
        nextDelay = 0;
        holdTime = 0;
        wrappedColumns = 0;
    }

    private boolean typing() {
        return shown < line.length();
    }

    private void revealCharacter() {
        char letter = line.charAt(shown++);
        if (!Character.isWhitespace(letter) && (shown == 1 || Character.isWhitespace(line.charAt(shown - 2)))) {
            if (words++ % 3 == 0) {
                audio.play(SoundFX.Cue.SPEECH);
            }
        }
        nextDelay = switch (letter) {
            case '.', '!', '?' -> CHAR_DELAY + 0.11;
            case ',', ':' -> CHAR_DELAY + 0.05;
            case ' ' -> 0;
            default -> CHAR_DELAY;
        };
    }

    private void playSplat() {
        if (!splatPlayed) {
            audio.play(SoundFX.Cue.SPLAT);
            splatPlayed = true;
        }
    }

    private void drawRows(Graphics2D g, int x, int y, int width, int spacing, int maxRows) {
        wrap(width / 4);
        int count = Math.min(maxRows, rows.size());
        for (int i = 0; i < count; i++) {
            Row row = rows.get(i);
            int visible = shown - row.start;
            if (visible <= 0) {
                break;
            }
            String text = row.text;
            if (visible < text.length()) {
                text = text.substring(0, visible);
            }
            PixelFont.small(g, text, x, y + i * spacing, PAPER);
        }
    }

    private void wrap(int columns) {
        if (wrappedColumns == columns) {
            return;
        }
        wrappedColumns = columns;
        rows.clear();
        int start = 0;
        while (start < line.length()) {
            int end = Math.min(line.length(), start + columns);
            if (end < line.length() && line.charAt(end) != ' ') {
                int space = line.lastIndexOf(' ', end);
                if (space > start) {
                    end = space;
                }
            }
            rows.add(new Row(start, line.substring(start, end)));
            start = end;
            while (start < line.length() && line.charAt(start) == ' ') {
                start++;
            }
        }
    }

    private record Row(int start, String text) {
    }
}
