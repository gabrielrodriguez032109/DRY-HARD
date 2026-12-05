import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class Entities {
    private static final int CROWN = 42;
    private static final int BASEBOARD = 116;
    private static final double WARNING_TIME = 1.5;
    private static final double REACH_TIME = 1.5;
    private static final double KEVIN_REACH_TIME = 3.2;
    private static final int KEVIN_HITS = 8;
    private static final int BARNABY_HITS = 3;
    private static final double ZAP_TIME = 0.2;
    private static final int ZAPPER_X = 286;
    private static final int ZAPPER_Y = 52;

    private static final int[][] CLOUD_PROFILE = {
        {-2, 10}, {-4, 13}, {-5, 15}, {-11, 22}, {-13, 27}, {-14, 31},
        {-15, 34}, {-18, 37}, {-20, 40}, {-21, 44}, {-21, 45}, {-22, 47},
        {-23, 48}, {-24, 51}, {-24, 51}, {-24, 51}, {-23, 50}, {-23, 49},
        {-22, 46}, {-20, 44}, {-19, 41}, {-17, 34}, {-10, 23}, {-5, 13}
    };
    private static final int[][] KEVIN_PRINT = {
        {0, -8, 26, 19}, {4, -12, 17, 25}, {9, -14, 7, 3}, {9, 12, 13, 4},
        {23, -7, 26, 5}, {38, -8, 13, 2}, {46, -5, 7, 4},
        {22, 0, 16, 4}, {23, 6, 12, 4}, {24, 11, 8, 3},
        {-3, -10, 4, 3}, {41, 1, 6, 2}, {51, -10, 2, 2}
    };
    private static final int[] DIGITS = {
        0b111_101_101_101_111, 0b010_110_010_010_111, 0b111_001_111_100_111,
        0b111_001_111_001_111, 0b101_101_111_001_001, 0b111_100_111_001_111,
        0b111_100_111_101_111, 0b111_001_010_010_010, 0b111_101_111_101_111,
        0b111_101_111_001_111, 0b000_010_111_010_000, 0b000_000_111_000_000
    };

    private static final Color INK = new Color(26, 25, 38);
    private static final Color GOLD = new Color(255, 220, 135);
    private static final Color CORAL = new Color(255, 153, 137);
    private static final Color DRIP_SHADOW = new Color(26, 39, 35, 170);
    private static final Color DRIP_HIGHLIGHT = new Color(231, 245, 202, 150);
    private static final Color STAIN = new Color(25, 32, 33, 83);
    private static final Color STAIN_EDGE = new Color(31, 38, 44, 37);
    private static final Color BOSS_STAIN = new Color(39, 27, 42, 113);
    private static final Color CLOUD_SHADOW = new Color(51, 85, 105, 144);
    private static final Color CLOUD_BODY = new Color(178, 211, 220, 166);
    private static final Color CLOUD_LIGHT = new Color(240, 252, 243, 120);
    private static final Color CLOUD_DARK = new Color(48, 74, 89, 155);
    private static final Color CLOUD_PIP = new Color(242, 252, 228, 225);

    private final Random random = new Random();
    private final List<Fly> flies = new ArrayList<>();
    private final List<Drip> drips = new ArrayList<>();
    private final List<Cloud> clouds = new ArrayList<>();
    private final List<Mark> marks = new ArrayList<>();
    private final List<Particle> particles = new ArrayList<>();
    private final List<FloatingNumber> numbers = new ArrayList<>();
    private Hand hand;
    private Kevin kevin;
    private Horsefly barnaby;
    private boolean kevinSeen;
    private boolean barnabySeen;
    private GameState.TutorialStep tutorialStep;
    private int[] zapXs;
    private int[] zapYs;
    private double zapLeft;
    private double flyTimer;
    private double dripTimer;
    private double cloudTimer;
    private double handTimer;

    Entities() {
        reset();
    }

    void reset() {
        flies.clear();
        drips.clear();
        clouds.clear();
        marks.clear();
        particles.clear();
        numbers.clear();
        hand = null;
        kevin = null;
        barnaby = null;
        kevinSeen = false;
        barnabySeen = false;
        tutorialStep = null;
        zapLeft = 0;
        flyTimer = 4.2;
        dripTimer = 8.5;
        cloudTimer = 16;
        handTimer = 2.8;
    }

    void beginTutorial(GameState.TutorialStep step) {
        tutorialStep = step;
        flies.clear();
        drips.clear();
        clouds.clear();
        hand = null;
        kevin = null;
        barnaby = null;
        if (step == GameState.TutorialStep.SWAT) {
            Fly buzzington = new Fly(false, 160, 160, 75, 1, -10);
            buzzington.elapsed = buzzington.approach;
            flies.add(buzzington);
        } else if (step == GameState.TutorialStep.DRIP) {
            Drip drip = new Drip(160, 7.5, -1);
            drip.y = 50;
            drips.add(drip);
        }
    }

    void updateTutorial(double dt) {
        for (Drip drip : drips) {
            drip.y += drip.speed * dt;
            if (drip.y >= BASEBOARD - 2) {
                drip.y = 50;
            }
        }
        updateEffects(dt);
    }

    void update(double dt, GameState game) {
        updateBosses(dt, game);
        updateSpawner(dt, game);
        for (Fly fly : flies) {
            if (fly.stuck()) {
                game.damage((fly.gnat ? 0.65 : 1.0) * dt);
            } else {
                fly.elapsed = Math.min(fly.approach, fly.elapsed + dt);
            }
        }
        int primer = game.level(Upgrade.PRIMER);
        for (int i = drips.size() - 1; i >= 0; i--) {
            Drip drip = drips.get(i);
            drip.y += drip.speed * dt / (1 + 0.4 * primer);
            if (drip.y >= BASEBOARD - 2) {
                drips.remove(i);
                marks.add(new Mark(drip.x, BASEBOARD - 1, drip.wiggle, MarkKind.STREAK));
                int loss = Math.max(1, (int) Math.round(12 / (1 + 0.55 * primer)));
                game.damage(loss);
                burst(drip.x, BASEBOARD - 4, DRIP_HIGHLIGHT, 6);
                floatNumber(drip.x, BASEBOARD - 8, -loss);
                game.sound(SoundFX.Cue.POKE);
                game.missedDrip();
            }
        }
        int dehumidifier = game.level(Upgrade.DEHUMIDIFIER);
        for (int i = clouds.size() - 1; i >= 0; i--) {
            Cloud cloud = clouds.get(i);
            cloud.elapsed += dt;
            cloud.brushCharge -= dt;
            cloud.x += cloud.direction * dt * 12;
            cloud.strength -= dt * (0.75 + dehumidifier * 0.95);
            if (cloud.strength <= 0) {
                clouds.remove(i);
                burst(cloud.x, cloud.y(), CLOUD_PIP, 8);
                if (dehumidifier > 0) {
                    reward(game, cloud.x, cloud.y(), 6);
                    game.sound(SoundFX.Cue.COIN);
                }
            }
        }
        if (hand != null) {
            hand.elapsed += dt;
            if (hand.elapsed >= WARNING_TIME + REACH_TIME) {
                marks.add(new Mark(hand.x(), hand.y, hand.direction, MarkKind.SMUDGE));
                burst(hand.x(), hand.y, CORAL, 10);
                floatNumber(hand.x(), hand.y - 6, -15);
                game.damage(15);
                game.sound(SoundFX.Cue.POKE);
                hand = null;
            }
        }
        updateEffects(dt);
    }

    private void updateBosses(double dt, GameState game) {
        if (!kevinSeen && game.dry >= 60) {
            kevinSeen = true;
            hand = null;
            kevin = new Kevin(random.nextBoolean() ? 1 : -1);
            game.sound(SoundFX.Cue.WARNING);
        }
        if (kevin != null) {
            kevin.elapsed += dt;
            kevin.flash = Math.max(0, kevin.flash - dt);
            if (kevin.elapsed >= WARNING_TIME + KEVIN_REACH_TIME) {
                int x = kevin.x();
                marks.add(new Mark(x, kevin.y, kevin.direction, MarkKind.KEVIN));
                burst(x - kevin.direction * 17, kevin.y, BOSS_STAIN, 25);
                floatNumber(x, kevin.y - 14, -20);
                game.damage(20);
                game.sound(SoundFX.Cue.SPLAT);
                kevin = null;
                game.kevinTouched();
            }
        }
        if (!barnabySeen && game.dry >= 85) {
            barnabySeen = true;
            boolean fromLeft = random.nextBoolean();
            Fly flight = new Fly(false, fromLeft ? -14 : 334, fromLeft ? 128 : 192, 72,
                2.1, random.nextDouble() * Math.PI * 2);
            barnaby = new Horsefly(flight);
            game.barnabyAppeared();
        }
        if (barnaby != null) {
            barnaby.flash = Math.max(0, barnaby.flash - dt);
            Fly flight = barnaby.flight;
            if (flight.stuck()) {
                game.damage(2 * dt);
            } else {
                flight.elapsed = Math.min(flight.approach, flight.elapsed + dt);
            }
        }
    }

    private void updateEffects(double dt) {
        zapLeft = Math.max(0, zapLeft - dt);
        particles.removeIf(particle -> !particle.update(dt));
        numbers.removeIf(number -> !number.update(dt));
    }

    private void updateSpawner(double dt, GameState game) {
        GameState.Phase phase = game.phase();
        double pressure = 1 + Math.min(0.40, (game.coat - 1) * 0.055);
        flyTimer -= dt;
        if (flyTimer <= 0) {
            if (flies.size() < 9) {
                flies.add(newFly());
            }
            flyTimer = spacing(switch (phase) {
                case GLOSSY -> 7.1;
                case TACKY -> 5.8;
                case SATIN -> 4.8;
                case CURING -> 3.9;
            }, pressure);
        }
        dripTimer -= dt;
        if (dripTimer <= 0) {
            if (drips.size() < 4) {
                drips.add(new Drip(32 + random.nextInt(251),
                    14 + random.nextDouble() * 4 + 1.2 * phase.ordinal(), random.nextInt(3) - 1));
            }
            dripTimer = spacing(switch (phase) {
                case GLOSSY -> 11;
                case TACKY -> 8.9;
                case SATIN -> 6.8;
                case CURING -> 7.5;
            }, pressure);
        }
        cloudTimer -= dt;
        if (cloudTimer <= 0) {
            if (clouds.size() < 2) {
                int direction = random.nextBoolean() ? 1 : -1;
                int x = direction == 1 ? 52 + random.nextInt(75) : 196 + random.nextInt(72);
                clouds.add(new Cloud(x, 64 + random.nextInt(30), direction));
            }
            cloudTimer = spacing(switch (phase) {
                case GLOSSY -> 19;
                case TACKY -> 17;
                case SATIN -> 14;
                case CURING -> 11.5;
            }, pressure);
        }
        boolean roomBeforeKevin = game.dry + (WARNING_TIME + REACH_TIME) * game.dryingRate() < 60;
        if (game.dry >= 55 && hand == null && kevin == null && (kevinSeen || roomBeforeKevin)) {
            handTimer -= dt;
            if (handTimer <= 0) {
                hand = new Hand(random.nextBoolean() ? 1 : -1, 62 + random.nextInt(32));
                handTimer = spacing(phase == GameState.Phase.CURING ? 9.2 : 11.8, pressure);
                game.sound(SoundFX.Cue.WARNING);
            }
        }
    }

    private double spacing(double interval, double pressure) {
        return interval * (0.87 + random.nextDouble() * 0.26) / pressure;
    }

    private Fly newFly() {
        boolean fromLeft = random.nextBoolean();
        boolean gnat = random.nextDouble() < 0.39;
        int end = fromLeft ? 45 + random.nextInt(158) : 118 + random.nextInt(155);
        return new Fly(gnat, fromLeft ? -5 : 325, end, 58 + random.nextInt(46),
            1.9 + random.nextDouble() * 1.5, random.nextDouble() * Math.PI * 2);
    }

    boolean cloudy() {
        return !clouds.isEmpty();
    }

    void evaporate(double dt, int x, int y, GameState game) {
        for (int i = clouds.size() - 1; i >= 0; i--) {
            Cloud cloud = clouds.get(i);
            if (Math.abs(x - cloud.x) > 28 || Math.abs(y - cloud.y()) > 20) {
                continue;
            }
            cloud.strength -= 14 * dt;
            if (cloud.strength <= 0) {
                clouds.remove(i);
                burst(cloud.x, cloud.y(), CLOUD_PIP, 12);
                reward(game, cloud.x, cloud.y(), 12);
                game.sound(SoundFX.Cue.COIN);
            }
        }
    }

    void interact(int x, int y, boolean initialClick, GameState game) {
        if (y < CROWN - 8 || y > BASEBOARD + 1) {
            return;
        }
        if (initialClick && kevin != null && kevin.contains(x, y)) {
            kevin.hits++;
            kevin.flash = 0.11;
            burst(x, y, GOLD, kevin.hits == KEVIN_HITS ? 23 : 5);
            game.sound(SoundFX.Cue.SWAT);
            if (kevin.hits == KEVIN_HITS) {
                reward(game, kevin.x(), kevin.y - 7, 32);
                kevin = null;
                game.kevinRepelled();
            }
            return;
        }
        if (initialClick && barnaby != null && barnaby.contains(x, y)) {
            barnaby.hits++;
            barnaby.flash = 0.12;
            burst(x, y, CLOUD_PIP, barnaby.hits == BARNABY_HITS ? 20 : 6);
            game.sound(SoundFX.Cue.SWAT);
            if (barnaby.hits == BARNABY_HITS) {
                reward(game, barnaby.flight.x(), barnaby.flight.y(), 25);
                barnaby = null;
            }
            return;
        }
        if (initialClick && hand != null && hand.contains(x, y)) {
            hand.hits++;
            burst(x, y, GOLD, hand.hits == 3 ? 12 : 5);
            game.sound(SoundFX.Cue.SWAT);
            if (hand.hits == 3) {
                reward(game, hand.x(), hand.y - 7, 18);
                hand = null;
            }
            return;
        }
        if (initialClick) {
            for (int i = flies.size() - 1; i >= 0; i--) {
                Fly fly = flies.get(i);
                if (Math.abs(x - fly.x()) <= 9 && Math.abs(y - fly.y()) <= 7) {
                    flies.remove(i);
                    burst(fly.x(), fly.y(), INK, fly.gnat ? 6 : 10);
                    game.sound(SoundFX.Cue.SWAT);
                    if (tutorialStep == GameState.TutorialStep.SWAT) {
                        game.tutorialFlySwatted();
                    } else {
                        reward(game, fly.x(), fly.y(), fly.gnat ? 7 : 9);
                        game.flySwatted();
                    }
                    return;
                }
            }
        }
        for (int i = drips.size() - 1; i >= 0; i--) {
            Drip drip = drips.get(i);
            if (Math.abs(x - drip.x) <= 6 && y >= CROWN - 4 && y <= drip.y + 5) {
                drips.remove(i);
                burst(drip.x, drip.y, DRIP_HIGHLIGHT, 9);
                game.sound(SoundFX.Cue.BRUSH);
                if (tutorialStep == GameState.TutorialStep.DRIP) {
                    game.tutorialDripSmoothed();
                } else {
                    reward(game, drip.x, drip.y, 10);
                }
                return;
            }
        }
        for (int i = clouds.size() - 1; i >= 0; i--) {
            Cloud cloud = clouds.get(i);
            if (cloud.contains(x, y) && cloud.scrub(x, y, initialClick)) {
                burst(x, y, CLOUD_PIP, cloud.strength <= 0 ? 12 : 4);
                game.sound(SoundFX.Cue.BRUSH);
                if (cloud.strength <= 0) {
                    clouds.remove(i);
                    reward(game, cloud.x, cloud.y(), 12);
                }
                return;
            }
        }
    }

    void zap(GameState game) {
        for (int i = 0; i < flies.size(); i++) {
            Fly fly = flies.get(i);
            if (!fly.stuck()) {
                continue;
            }
            flies.remove(i);
            zapXs = new int[7];
            zapYs = new int[7];
            zapXs[0] = ZAPPER_X;
            zapYs[0] = ZAPPER_Y;
            for (int point = 1; point < 6; point++) {
                double amount = point / 6.0;
                zapXs[point] = (int) (ZAPPER_X + (fly.x() - ZAPPER_X) * amount) + random.nextInt(7) - 3;
                zapYs[point] = (int) (ZAPPER_Y + (fly.y() - ZAPPER_Y) * amount) + random.nextInt(13) - 6;
            }
            zapXs[6] = (int) fly.x();
            zapYs[6] = (int) fly.y();
            zapLeft = ZAP_TIME;
            burst(fly.x(), fly.y(), CLOUD_PIP, 10);
            reward(game, fly.x(), fly.y(), 5);
            game.sound(SoundFX.Cue.ZAP);
            return;
        }
    }

    private void reward(GameState game, double x, double y, int amount) {
        long previousPatience = (long) game.patience;
        game.reward(amount);
        floatNumber(x, y - 5, (long) game.patience - previousPatience);
    }

    private void burst(double x, double y, Color color, int amount) {
        for (int i = 0; i < amount; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 13 + random.nextDouble() * 36;
            particles.add(new Particle(x, y, Math.cos(angle) * speed, Math.sin(angle) * speed,
                0.23 + random.nextDouble() * 0.26, 1 + random.nextInt(2), color));
        }
    }

    private void floatNumber(double x, double y, long amount) {
        int left = (int) Math.max(12, Math.min(296, x - 5));
        numbers.add(new FloatingNumber(left, Math.max(50, y), amount));
    }

    void drawWallMarks(Graphics2D g) {
        for (Mark mark : marks) {
            switch (mark.kind) {
                case SMUDGE -> drawSmudge(g, mark.x, mark.y, mark.direction);
                case KEVIN -> drawKevinPrint(g, mark);
                case STREAK -> {
                    drawStreak(g, mark.x, mark.y, mark.direction);
                    g.setColor(STAIN);
                    g.fillRect(mark.x - 2, mark.y - 2, 5, 3);
                    g.fillRect(mark.x - 3, mark.y, 7, 1);
                }
            }
        }
        for (Drip drip : drips) {
            drawStreak(g, drip.x, (int) drip.y, drip.wiggle);
        }
    }

    void draw(Graphics2D g, GameState game) {
        for (Cloud cloud : clouds) {
            drawCloud(g, cloud);
        }
        for (Drip drip : drips) {
            drawDrip(g, drip);
        }
        for (Fly fly : flies) {
            PixelArt.drawFly(g, (int) Math.round(fly.x()), (int) Math.round(fly.y()),
                fly.gnat, fly.stuck(), game.time);
        }
        if (tutorialStep == GameState.TutorialStep.SWAT && !flies.isEmpty()) {
            drawTag(g, "Sir Buzzington", 160, 61, GOLD);
        }
        if (barnaby != null) {
            drawBarnaby(g, barnaby, game.time);
        }
        if (zapLeft > 0) {
            g.setColor(new Color(78, 130, 246, (int) (191 * zapLeft / ZAP_TIME)));
            g.drawPolyline(zapXs, zapYs, zapXs.length);
            g.translate(0, 1);
            g.setColor(new Color(214, 248, 255, (int) (255 * zapLeft / ZAP_TIME)));
            g.drawPolyline(zapXs, zapYs, zapXs.length);
            g.translate(0, -1);
        }
        if (hand != null) {
            drawHand(g, hand);
        }
        if (kevin != null) {
            drawKevin(g, kevin);
        }
        for (Particle particle : particles) {
            particle.draw(g);
        }
        for (FloatingNumber number : numbers) {
            number.draw(g);
        }
    }

    private static void drawStreak(Graphics2D g, int x, int y, int wiggle) {
        int height = Math.max(2, y - CROWN);
        g.setColor(STAIN_EDGE);
        g.fillRect(x - 2, CROWN, 4, height);
        g.setColor(STAIN);
        g.fillRect(x, CROWN, 2, height / 2);
        g.fillRect(x + wiggle, CROWN + height / 2, 2, (height + 1) / 2);
    }

    private static void drawSmudge(Graphics2D g, int tip, int y, int direction) {
        int x = direction == 1 ? tip - 13 : tip;
        g.setColor(STAIN_EDGE);
        g.fillRect(x - 2, y - 3, 17, 6);
        g.fillRect(x + 2, y - 5, 10, 10);
        g.setColor(STAIN);
        g.fillRect(x + 1, y - 2, 13, 4);
        g.fillRect(x + 4, y - 3, 7, 6);
        g.fillRect(x + 7, y - 4, 3, 8);
    }

    private static void drawKevinPrint(Graphics2D g, Mark mark) {
        int origin = mark.x - 50 * mark.direction;
        for (int[] smear : KEVIN_PRINT) {
            int left = mark.direction == 1 ? origin + smear[0] : origin - smear[0] - smear[2];
            g.setColor(STAIN_EDGE);
            g.fillRect(left - 2, mark.y + smear[1] - 2, smear[2] + 4, smear[3] + 4);
            g.setColor(BOSS_STAIN);
            g.fillRect(left, mark.y + smear[1], smear[2], smear[3]);
        }
    }

    private static void drawDrip(Graphics2D g, Drip drip) {
        int x = drip.x;
        int y = (int) drip.y;
        g.setColor(DRIP_SHADOW);
        g.fillRect(x - 1, y - 6, 2, 4);
        g.fillRect(x - 2, y - 2, 5, 4);
        g.fillRect(x - 1, y + 2, 3, 1);
        g.setColor(DRIP_HIGHLIGHT);
        g.fillRect(x, y - 3, 1, 4);
        g.fillRect(x + 1, y, 1, 1);
    }

    private static void drawCloud(Graphics2D g, Cloud cloud) {
        int x = (int) cloud.x;
        int y = (int) cloud.y();
        double scale = cloud.scale();
        g.setColor(CLOUD_SHADOW);
        drawCloudProfile(g, x, y + 2, scale);
        g.setColor(CLOUD_BODY);
        drawCloudProfile(g, x, y, scale);
        g.setColor(CLOUD_LIGHT);
        g.fillRect(x - (int) (10 * scale), y - (int) (6 * scale), Math.max(2, (int) (21 * scale)), 2);
        g.fillRect(x + (int) (3 * scale), y - (int) (9 * scale), Math.max(2, (int) (7 * scale)), 1);
        int pips = Math.max(1, (int) Math.ceil(cloud.strength / 1.5));
        for (int i = 0; i < 4; i++) {
            g.setColor(i < pips ? CLOUD_PIP : CLOUD_DARK);
            g.fillRect(x - 7 + 4 * i, y + 2, 3, 2);
        }
    }

    private static void drawCloudProfile(Graphics2D g, int x, int y, double scale) {
        int height = (int) (CLOUD_PROFILE.length * scale);
        for (int row = 0; row < height; row++) {
            int[] span = CLOUD_PROFILE[(int) (row / scale)];
            g.fillRect(x + (int) (span[0] * scale), y - (int) (14 * scale) + row,
                (int) (span[1] * scale), 1);
        }
    }

    private static void drawHand(Graphics2D g, Hand hand) {
        if (hand.elapsed < WARNING_TIME) {
            int x = hand.direction == 1 ? 5 : 302;
            int y = hand.y - 7;
            g.setColor(INK);
            g.fillRect(x, y, 13, 14);
            g.setColor((int) (hand.elapsed * 8) % 2 == 0 ? GOLD : CORAL);
            g.fillRect(x + 1, y + 1, 11, 12);
            g.setColor(INK);
            g.fillRect(x + 6, y + 3, 2, 5);
            g.fillRect(x + 6, y + 10, 2, 2);
            return;
        }
        int x = hand.x();
        PixelArt.drawHand(g, x, hand.y, hand.direction);
        int pipsX = Math.max(2, Math.min(306, x - 5));
        g.setColor(INK);
        g.fillRect(pipsX - 1, hand.y - 14, 13, 5);
        for (int i = 0; i < 3; i++) {
            g.setColor(i < 3 - hand.hits ? CORAL : CLOUD_DARK);
            g.fillRect(pipsX + 4 * i, hand.y - 13, 3, 3);
        }
    }

    private static void drawKevin(Graphics2D g, Kevin kevin) {
        if (kevin.elapsed < WARNING_TIME) {
            Color light = (int) (kevin.elapsed * 7) % 2 == 0 ? GOLD : CORAL;
            g.setColor(INK);
            g.fillRect(76, 46, 168, 17);
            g.setColor(light);
            g.drawRect(77, 47, 165, 14);
            g.fillRect(80, 50, 3, 9);
            g.fillRect(237, 50, 3, 9);
            PixelFont.largeCentered(g, "KEVIN WANTS TO TOUCH IT!", 160, 51, light, 1);
            return;
        }
        int x = kevin.x();
        int center = x - kevin.direction * 19;
        PixelArt.drawKevinHand(g, x, kevin.y, kevin.direction, kevin.flash > 0);
        drawTag(g, "Is it dry yet?", center, kevin.y - 22, GOLD);
        drawHitPips(g, center, kevin.y - 12, KEVIN_HITS, kevin.hits, CORAL);
    }

    private static void drawBarnaby(Graphics2D g, Horsefly horsefly, double time) {
        Fly flight = horsefly.flight;
        int x = (int) Math.round(flight.x());
        int y = (int) Math.round(flight.y());
        PixelArt.drawHorsefly(g, x, y, flight.stuck(), time, horsefly.flash > 0);
        drawTag(g, "Barnaby the Horsefly", x, y - 24, GOLD);
        drawHitPips(g, x, y - 14, BARNABY_HITS, horsefly.hits, GOLD);
    }

    private static void drawTag(Graphics2D g, String name, int center, int y, Color color) {
        int width = name.length() * 4 + 5;
        int left = Math.max(3, Math.min(317 - width, center - width / 2));
        g.setColor(INK);
        g.fillRect(left, y, width, 9);
        PixelFont.small(g, name, left + 3, y + 2, color);
    }

    private static void drawHitPips(Graphics2D g, int center, int y, int total, int hits, Color active) {
        int width = total * 4 + 1;
        int left = Math.max(3, Math.min(317 - width, center - width / 2));
        g.setColor(INK);
        g.fillRect(left, y, width, 5);
        for (int i = 0; i < total; i++) {
            g.setColor(i < total - hits ? active : CLOUD_DARK);
            g.fillRect(left + 1 + i * 4, y + 1, 3, 3);
        }
    }

    private static final class Fly {
        final boolean gnat;
        final int startX;
        final int endX;
        final int centerY;
        final double approach;
        final double phase;
        double elapsed;

        Fly(boolean gnat, int startX, int endX, int centerY, double approach, double phase) {
            this.gnat = gnat;
            this.startX = startX;
            this.endX = endX;
            this.centerY = centerY;
            this.approach = approach;
            this.phase = phase;
        }

        boolean stuck() {
            return elapsed >= approach;
        }

        double x() {
            double travel = elapsed / approach;
            return startX + (endX - startX) * travel + Math.sin(phase + elapsed * 15) * 3 * (1 - travel);
        }

        double y() {
            double travel = elapsed / approach;
            return centerY + Math.sin(phase + elapsed * 10) * (9 - 5 * travel);
        }
    }

    private static final class Drip {
        final int x;
        final double speed;
        final int wiggle;
        double y = CROWN + 3;

        Drip(int x, double speed, int wiggle) {
            this.x = x;
            this.speed = speed;
            this.wiggle = wiggle;
        }
    }

    private static final class Cloud {
        final int centerY;
        final int direction;
        double x;
        double elapsed;
        double strength = 5.8;
        double brushCharge;
        int lastX = -100;
        int lastY = -100;

        Cloud(int x, int y, int direction) {
            this.x = x;
            centerY = y;
            this.direction = direction;
        }

        double y() {
            return centerY + 4 * Math.sin(elapsed * 2);
        }

        double scale() {
            return 0.61 + 0.39 * strength / 5.8;
        }

        boolean contains(int x, int y) {
            return Math.abs(x - this.x) < 27 * scale() && Math.abs(y - y()) < 14 * scale();
        }

        boolean scrub(int x, int y, boolean initialClick) {
            int difference = Math.abs(x - lastX) + Math.abs(y - lastY);
            if (brushCharge > 0 || (!initialClick && difference < 5)) {
                return false;
            }
            brushCharge = 0.065;
            strength -= 1.55;
            lastX = x;
            lastY = y;
            return true;
        }
    }

    private static final class Hand {
        final int direction;
        final int y;
        double elapsed;
        int hits;

        Hand(int direction, int y) {
            this.direction = direction;
            this.y = y;
        }

        int x() {
            double travel = Math.min(1, Math.max(0, (elapsed - WARNING_TIME) / REACH_TIME));
            int reach = (int) (61 * travel * (2 - travel));
            return direction == 1 ? reach - 3 : 322 - reach;
        }

        boolean contains(int x, int y) {
            int fromTip = (x - x()) * direction;
            return elapsed >= WARNING_TIME && fromTip >= -32 && fromTip <= 5 && Math.abs(y - this.y) <= 10;
        }
    }

    private static final class Kevin {
        final int direction;
        final int y = 77;
        double elapsed;
        double flash;
        int hits;

        Kevin(int direction) {
            this.direction = direction;
        }

        int x() {
            double travel = Math.max(0, Math.min(1, (elapsed - WARNING_TIME) / KEVIN_REACH_TIME));
            int reach = (int) (93 * travel * (2 - travel));
            return direction == 1 ? reach - 3 : 322 - reach;
        }

        boolean contains(int x, int y) {
            int fromTip = (x - x()) * direction;
            return elapsed >= WARNING_TIME && fromTip >= -58 && fromTip <= 6
                && y >= this.y - 10 && y <= this.y + 18;
        }
    }

    private static final class Horsefly {
        final Fly flight;
        double flash;
        int hits;

        Horsefly(Fly flight) {
            this.flight = flight;
        }

        boolean contains(int x, int y) {
            return Math.abs(x - flight.x()) <= 14 && Math.abs(y - flight.y()) <= 10;
        }
    }

    private enum MarkKind { STREAK, SMUDGE, KEVIN }

    private record Mark(int x, int y, int direction, MarkKind kind) {}

    private static final class Particle {
        double x;
        double y;
        final double dx;
        double dy;
        double life;
        final int size;
        final Color color;

        Particle(double x, double y, double dx, double dy, double life, int size, Color color) {
            this.x = x;
            this.y = y;
            this.dx = dx;
            this.dy = dy;
            this.life = life;
            this.size = size;
            this.color = color;
        }

        boolean update(double dt) {
            life -= dt;
            x += dx * dt;
            y += dy * dt;
            dy += 94 * dt;
            return life > 0;
        }

        void draw(Graphics2D g) {
            if (y >= CROWN - 6 && y <= BASEBOARD + 2) {
                g.setColor(color);
                g.fillRect((int) x, (int) y, size, size);
            }
        }
    }

    private static final class FloatingNumber {
        final int x;
        double y;
        double life = 0.82;
        final long amount;
        final String digits;

        FloatingNumber(int x, double y, long amount) {
            this.x = x;
            this.y = y;
            this.amount = amount;
            digits = Long.toString(Math.abs(amount));
        }

        boolean update(double dt) {
            life -= dt;
            y = Math.max(CROWN - 6, y - dt * 15);
            return life > 0;
        }

        void draw(Graphics2D g) {
            if (life < 0.18 && (int) (life * 40) % 2 == 0) {
                return;
            }
            drawNumber(g, x + 1, (int) y + 1, INK);
            drawNumber(g, x, (int) y, amount > 0 ? GOLD : CORAL);
        }

        private void drawNumber(Graphics2D g, int x, int y, Color color) {
            g.setColor(color);
            drawGlyph(g, x, y, amount > 0 ? 10 : 11);
            for (int i = 0; i < digits.length(); i++) {
                x += 4;
                drawGlyph(g, x, y, digits.charAt(i) - '0');
            }
        }

        private static void drawGlyph(Graphics2D g, int x, int y, int glyph) {
            for (int row = 0; row < 5; row++) {
                for (int col = 0; col < 3; col++) {
                    if ((DIGITS[glyph] & (1 << (14 - row * 3 - col))) != 0) {
                        g.fillRect(x + col, y + row, 1, 1);
                    }
                }
            }
        }
    }
}
