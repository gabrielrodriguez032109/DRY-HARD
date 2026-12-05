import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayDeque;
import java.util.EnumSet;
import java.util.prefs.Preferences;

final class Achievements {
    enum Trophy {
        FIRST_BLOOD("First Blood", "SWAT YOUR FIRST FLY."),
        WIND_TUNNEL("Wind Tunnel Engineer", "OWN 5 DESK FANS ON ONE COAT."),
        KEVIN("Not Today, Kevin", "REPEL KEVIN BEFORE CONTACT."),
        NIGHTMARE("Bob Ross's Nightmare", "FINISH WITH UNDER 15% QUALITY."),
        MUSEUM("Museum Grade", "FINISH AT 100% UNTOUCHED QUALITY."),
        COAT_THREE("Seek Professional Help", "COMPLETE COAT #3.");

        final String title;
        final String description;

        Trophy(String title, String description) {
            this.title = title;
            this.description = description;
        }
    }

    private static final Color INK = new Color(15, 21, 29);
    private static final Color PANEL = new Color(25, 38, 49);
    private static final Color FRAME = new Color(65, 85, 90);
    private static final Color GOLD = new Color(249, 194, 112);
    private static final Color LIGHT = new Color(249, 238, 208);
    private static final Color MUTED = new Color(157, 181, 181);
    private static final int[] TROPHY_PIXELS = {
        0b001111100, 0b111111111, 0b101111101, 0b011111110, 0b001111100,
        0b000111000, 0b000010000, 0b000010000, 0b001111100
    };
    private static final double TOAST_SECONDS = 3.0;

    private final SoundFX audio;
    private final Preferences storage;
    private final EnumSet<Trophy> unlocked = EnumSet.noneOf(Trophy.class);
    private final ArrayDeque<Trophy> queued = new ArrayDeque<>();
    private Trophy showing;
    private double age;

    Achievements(SoundFX audio, boolean persist) {
        this.audio = audio;
        storage = persist ? openStorage() : null;
        if (storage != null) {
            for (Trophy trophy : Trophy.values()) {
                if (storage.getBoolean(trophy.name(), false)) {
                    unlocked.add(trophy);
                }
            }
        }
    }

    private static Preferences openStorage() {
        try {
            return Preferences.userRoot().node("dry-hard/trophies");
        } catch (SecurityException ignored) {
            return null;
        }
    }

    boolean has(Trophy trophy) {
        return unlocked.contains(trophy);
    }

    void unlock(Trophy trophy) {
        if (!unlocked.add(trophy)) {
            return;
        }
        if (storage != null) {
            try {
                storage.putBoolean(trophy.name(), true);
            } catch (SecurityException ignored) {
                // This session still retains the trophy when preferences are locked.
            }
        }
        queued.addLast(trophy);
        if (showing == null) {
            nextToast();
        }
    }

    void update(double dt) {
        if (showing != null) {
            age += dt;
            if (age >= TOAST_SECONDS) {
                nextToast();
            }
        }
    }

    private void nextToast() {
        showing = queued.pollFirst();
        age = 0;
        if (showing != null) {
            audio.play(SoundFX.Cue.TROPHY);
        }
    }

    void drawToast(Graphics2D g) {
        if (showing == null) {
            return;
        }
        double slide = Math.min(1.0, Math.min(age, TOAST_SECONDS - age) / 0.28);
        int y = 10 + (int) Math.round(24 * slide);
        Graphics2D toast = (Graphics2D) g.create();
        try {
            toast.clipRect(0, 30, 320, 150);
            rect(toast, INK, 196, y + 2, 118, 22);
            rect(toast, GOLD, 194, y, 118, 22);
            rect(toast, PANEL, 195, y + 1, 116, 20);
            drawTrophy(toast, 200, y + 6, GOLD);
            PixelFont.small(toast, "TROPHY UNLOCKED", 213, y + 4, GOLD);
            PixelFont.small(toast, showing.title, 213, y + 13, LIGHT);
        } finally {
            toast.dispose();
        }
    }

    void drawViewer(Graphics2D g) {
        Trophy[] trophies = Trophy.values();
        PixelFont.small(g, unlocked.size() + " / " + trophies.length + " UNLOCKED", 209, 35, GOLD);
        for (int i = 0; i < trophies.length; i++) {
            Trophy trophy = trophies[i];
            boolean earned = has(trophy);
            int y = 45 + i * 16;
            rect(g, earned ? GOLD : FRAME, 34, y, 252, 14);
            rect(g, PANEL, 35, y + 1, 250, 12);
            drawTrophy(g, 39, y + 2, earned ? GOLD : FRAME);
            PixelFont.small(g, trophy.title, 53, y + 4, earned ? LIGHT : MUTED);
            PixelFont.small(g, trophy.description, 150, y + 4, MUTED);
        }
    }

    private void drawTrophy(Graphics2D g, int x, int y, Color color) {
        g.setColor(color);
        for (int row = 0; row < TROPHY_PIXELS.length; row++) {
            for (int column = 0; column < 9; column++) {
                if ((TROPHY_PIXELS[row] & (1 << (8 - column))) != 0) {
                    g.fillRect(x + column, y + row, 1, 1);
                }
            }
        }
    }

    private void rect(Graphics2D g, Color color, int x, int y, int width, int height) {
        g.setColor(color);
        g.fillRect(x, y, width, height);
    }
}
