import java.util.Arrays;
import java.util.Locale;

final class GameState {
    enum Screen { TITLE, TROPHIES, CUTSCENE, TUTORIAL, PLAYING, VICTORY, GAME_OVER, PRESTIGE }
    enum TutorialStep { SWAT, DRIP, FAN }
    enum Ending { STANDARD, PERFECTIONIST, EXISTENTIAL }

    enum Phase {
        GLOSSY("Glossy wet", 1.00),
        TACKY("Tacky", 0.94),
        SATIN("Satin", 0.87),
        CURING("Curing", 0.80);

        private static final Phase[] ALL = values();
        final String label;
        final double dryingFactor;

        Phase(String label, double dryingFactor) {
            this.label = label;
            this.dryingFactor = dryingFactor;
        }

        static Phase at(double dry) {
            return ALL[Math.min(ALL.length - 1, (int) (dry / 25))];
        }
    }

    static final double HAIRDRYER_DURATION = 3.0;
    static final double HAIRDRYER_COOLDOWN = 12.0;
    private static final int COLS = 12;
    private static final int ROWS = 3;
    private static final int ZONE_SIZE = 25;
    private static final int HEAT_RADIUS_SQUARED = 58 * 58;

    final Entities entities = new Entities();
    final SoundFX audio = new SoundFX();
    final Narrator narrator = new Narrator(audio);
    final Achievements achievements;

    Screen screen = Screen.TITLE;
    TutorialStep tutorialStep = TutorialStep.SWAT;
    Ending ending = Ending.STANDARD;
    boolean paused;
    boolean untouched = true;
    double dry;
    double quality = 100;
    double time;
    double screenTime;
    double patience;
    int coat = 1;
    double hairdryerActive;
    double hairdryerCooldown;

    private final int[] levels = new int[Upgrade.ALL.length];
    // Each patch cures independently so aiming Overdrive at wet paint has a local effect.
    private final double[] patches = new double[ROWS * COLS];
    private int pointerX = -1;
    private int pointerY = -1;
    private double zapTimer;
    private double earnedPassively;
    private double idleTime;
    private boolean idleQuipPlayed;
    private double nextDamageQuip;
    private boolean nextDripQuip;
    private String shopNotice = "";
    private double noticeTime;

    GameState() {
        this(false);
    }

    GameState(boolean persistTrophies) {
        achievements = new Achievements(audio, persistTrophies);
    }

    boolean active() {
        return screen == Screen.PLAYING && !paused;
    }

    boolean interacting() {
        return (screen == Screen.PLAYING || screen == Screen.TUTORIAL) && !paused;
    }

    void update(double dt) {
        achievements.update(dt);
        if (paused) {
            return;
        }
        screenTime += dt;
        narrator.update(dt, screen != Screen.PLAYING);
        switch (screen) {
            case PLAYING -> updatePlaying(dt);
            case TUTORIAL -> entities.updateTutorial(dt);
            default -> { }
        }
    }

    private void updatePlaying(double dt) {
        time += dt;
        idleTime += dt;
        if (idleTime >= 10 && !idleQuipPlayed) {
            idleQuipPlayed = true;
            narrator.say("Blink twice if you're actually enjoying this.");
        }
        noticeTime = Math.max(0, noticeTime - dt);
        entities.update(dt, this);
        if (quality <= 0) {
            setScreen(Screen.GAME_OVER);
            sound(SoundFX.Cue.LOSE);
            narrator.say("Looks like a toddler fought a paint roller and lost.");
            return;
        }
        updateZapper(dt);

        double heatedTime = Math.min(dt, hairdryerActive);
        if (heatedTime > 0 && aimingAtWall()) {
            entities.evaporate(heatedTime, pointerX, pointerY, this);
        }
        double before = dry;
        advancePaint(dt, heatedTime);
        updateHairdryerClock(dt, heatedTime);

        double income = (dry - before) * 2.5 * multiplier();
        int oldMilestone = (int) (earnedPassively / 25);
        earnedPassively += income;
        patience += income;
        if (dry >= 100) {
            win();
        } else if ((int) (earnedPassively / 25) > oldMilestone) {
            sound(SoundFX.Cue.COIN);
        }
    }

    private void updateZapper(double dt) {
        int zapLevel = level(Upgrade.ZAPPER);
        if (zapLevel > 0) {
            zapTimer -= dt;
            if (zapTimer <= 0) {
                entities.zap(this);
                zapTimer = zapInterval(zapLevel);
            }
        }
    }

    private void advancePaint(double dt, double heatedTime) {
        double rate = baseRate();
        double total = 0;
        for (int i = 0; i < patches.length; i++) {
            double exposure = dt + (heatedTime > 0 && heatedPatch(i) ? 2 * heatedTime : 0);
            patches[i] = Math.min(100, patches[i] + rate * exposure);
            total += patches[i];
        }
        dry = total / patches.length;
    }

    private double baseRate() {
        double equipment = 1.18 + level(Upgrade.FAN) * 0.28 + level(Upgrade.LAMP) * 0.65;
        return equipment * phase().dryingFactor * multiplier() * (entities.cloudy() ? 0.5 : 1.0);
    }

    double dryingRate() {
        double total = 0;
        for (int i = 0; i < patches.length; i++) {
            if (patches[i] < 100) {
                total += hairdryerActive > 0 && heatedPatch(i) ? 3 : 1;
            }
        }
        return baseRate() * total / patches.length;
    }

    boolean aimingAtWall() {
        return pointerX >= 10 && pointerX < 310 && pointerY >= 42 && pointerY < 117;
    }

    private boolean heatedPatch(int i) {
        int dx = 10 + (i % COLS) * ZONE_SIZE + ZONE_SIZE / 2 - pointerX;
        int dy = 42 + (i / COLS) * ZONE_SIZE + ZONE_SIZE / 2 - pointerY;
        return aimingAtWall() && dx * dx + dy * dy <= HEAT_RADIUS_SQUARED;
    }

    void pointAt(int x, int y) {
        pointerX = x;
        pointerY = y;
    }

    void activateHairdryer() {
        if (active() && hairdryerActive <= 0 && hairdryerCooldown <= 0) {
            hairdryerActive = HAIRDRYER_DURATION;
            audio.setHairdryer(true);
            notice("OVERDRIVE! AIM AT WET PAINT OR HUMIDITY.");
        }
    }

    private void updateHairdryerClock(double dt, double heatedTime) {
        if (hairdryerActive > 0) {
            hairdryerActive = Math.max(0, hairdryerActive - heatedTime);
            if (hairdryerActive > 1e-9) {
                return;
            }
            hairdryerActive = 0;
            hairdryerCooldown = HAIRDRYER_COOLDOWN;
            audio.setHairdryer(false);
        }
        hairdryerCooldown = Math.max(0, hairdryerCooldown - (dt - heatedTime));
    }

    Phase phase() {
        return Phase.at(dry);
    }

    double multiplier() {
        return 1 + (coat - 1) * 0.25;
    }

    int palette() {
        return (coat - 1) % 4;
    }

    int nextPalette() {
        return coat % 4;
    }

    int level(Upgrade upgrade) {
        return levels[upgrade.ordinal()];
    }

    boolean canBuy(Upgrade upgrade) {
        int level = level(upgrade);
        return buyable(upgrade) && level < Upgrade.MAX_LEVEL && patience >= upgrade.cost(level);
    }

    private boolean buyable(Upgrade upgrade) {
        return active() || (!paused && screen == Screen.TUTORIAL && tutorialStep == TutorialStep.FAN
            && upgrade == Upgrade.FAN);
    }

    void buy(Upgrade upgrade) {
        if (!buyable(upgrade)) {
            return;
        }
        int level = level(upgrade);
        if (level >= Upgrade.MAX_LEVEL) {
            notice("ALREADY AT MAX LEVEL.");
            return;
        }
        int price = upgrade.cost(level);
        if (patience < price) {
            notice("NEED " + (int) Math.ceil(price - patience) + " MORE PATIENCE.");
            return;
        }
        patience -= price;
        levels[upgrade.ordinal()] = level + 1;
        if (upgrade == Upgrade.ZAPPER) {
            zapTimer = level == 0 ? 0.6 : Math.min(zapTimer, zapInterval(level + 1));
        }
        notice(upgrade.name.toUpperCase(Locale.ROOT) + " LV " + (level + 1));
        sound(SoundFX.Cue.UPGRADE);
        if (screen == Screen.TUTORIAL) {
            entities.reset();
            beginPlaying();
            narrator.say("Fan deployed. You are now overqualified to watch a wall.");
        } else if (upgrade == Upgrade.FAN) {
            if (level + 1 == 3) {
                narrator.say("Congratulations, you've invented a wind tunnel.");
            } else if (level + 1 == 5) {
                achievements.unlock(Achievements.Trophy.WIND_TUNNEL);
            }
        }
    }

    private double zapInterval(int level) {
        return 5.2 - 0.65 * level;
    }

    String shopNotice() {
        return noticeTime > 0 ? shopNotice : "";
    }

    String shopHint() {
        if (screen == Screen.TUTORIAL) {
            return switch (tutorialStep) {
                case SWAT -> "FIELD TRAINING 1/3: CLICK SIR BUZZINGTON.";
                case DRIP -> "FIELD TRAINING 2/3: BRUSH THE DRIP.";
                case FAN -> "FIELD TRAINING 3/3: BUY THE DESK FAN.";
            };
        }
        return "SPEND PATIENCE ON UPGRADES.";
    }

    private void notice(String message) {
        shopNotice = message;
        noticeTime = 2.0;
    }

    void registerClick() {
        if (active()) {
            idleTime = 0;
            idleQuipPlayed = false;
        }
    }

    void damage(double amount) {
        if (amount <= 0 || quality <= 0) {
            return;
        }
        quality = Math.max(0, quality - amount);
        untouched = false;
        if (time >= nextDamageQuip && quality > 0) {
            narrator.quip("Your security deposit just wept.");
            nextDamageQuip = time + 8;
        }
    }

    void reward(double amount) {
        patience += amount * multiplier();
    }

    void flySwatted() {
        achievements.unlock(Achievements.Trophy.FIRST_BLOOD);
    }

    void missedDrip() {
        narrator.say(nextDripQuip ? "Your security deposit just wept." : "Modern art. Very bold.");
        nextDripQuip = !nextDripQuip;
    }

    void kevinRepelled() {
        achievements.unlock(Achievements.Trophy.KEVIN);
        narrator.say("Eight slaps. Finally, a roommate boundary he understands.");
    }

    void kevinTouched() {
        narrator.say("Kevin: Yep, still wet.");
    }

    void barnabyAppeared() {
        narrator.say("Barnaby the Horsefly. Yes, the sunglasses are prescription.");
    }

    void sound(SoundFX.Cue cue) {
        audio.play(cue);
    }

    void primaryAction() {
        if (paused) {
            togglePause();
            return;
        }
        switch (screen) {
            case TITLE -> {
                setScreen(Screen.CUTSCENE);
                narrator.startCutscene();
                sound(SoundFX.Cue.SELECT);
            }
            case CUTSCENE -> {
                if (narrator.advanceCutscene()) {
                    startTutorial();
                }
            }
            case GAME_OVER -> restart();
            case VICTORY -> {
                setScreen(Screen.PRESTIGE);
                narrator.say("Fresh paint. Same wall. An alarming sense of commitment.");
                sound(SoundFX.Cue.SELECT);
            }
            case PRESTIGE -> {
                coat++;
                restart();
            }
            case TROPHIES -> goToTitle();
            default -> { }
        }
    }

    void showTrophies() {
        if (screen == Screen.TITLE) {
            setScreen(Screen.TROPHIES);
            sound(SoundFX.Cue.SELECT);
        }
    }

    void goToTitle() {
        setScreen(Screen.TITLE);
        narrator.clear();
        sound(SoundFX.Cue.SELECT);
    }

    void skipCutscene() {
        if (screen == Screen.CUTSCENE) {
            startTutorial();
        }
    }

    private void startTutorial() {
        coat = 1;
        resetWall();
        setScreen(Screen.TUTORIAL);
        setTutorialStep(TutorialStep.SWAT);
    }

    private void setTutorialStep(TutorialStep step) {
        tutorialStep = step;
        entities.beginTutorial(step);
        narrator.tutorial(step.ordinal());
    }

    void tutorialFlySwatted() {
        if (screen == Screen.TUTORIAL && tutorialStep == TutorialStep.SWAT) {
            flySwatted();
            setTutorialStep(TutorialStep.DRIP);
        }
    }

    void tutorialDripSmoothed() {
        if (screen == Screen.TUTORIAL && tutorialStep == TutorialStep.DRIP) {
            patience = 15;
            sound(SoundFX.Cue.COIN);
            setTutorialStep(TutorialStep.FAN);
        }
    }

    private void win() {
        setScreen(Screen.VICTORY);
        sound(SoundFX.Cue.VICTORY);
        if (quality < 15) {
            achievements.unlock(Achievements.Trophy.NIGHTMARE);
        }
        if (untouched && quality == 100) {
            achievements.unlock(Achievements.Trophy.MUSEUM);
        }
        if (coat >= 3) {
            achievements.unlock(Achievements.Trophy.COAT_THREE);
        }
        ending = coat >= 3 ? Ending.EXISTENTIAL : untouched && quality == 100
            ? Ending.PERFECTIONIST : Ending.STANDARD;
        narrator.say("I'm genuinely worried about you. Ready for Coat #2?");
        narrator.followUp(switch (ending) {
            case STANDARD -> quality < 15
                ? "The landlord returned half. Honestly, that wall owes him money."
                : "The landlord returned half your deposit. Reluctantly.";
            case PERFECTIONIST -> "I take it all back. It's actually breathtaking.";
            case EXISTENTIAL -> "I quit. Here's the microphone. The wall has your number.";
        });
    }

    void quickRestart() {
        switch (screen) {
            case TUTORIAL -> startTutorial();
            case PLAYING, VICTORY, GAME_OVER, PRESTIGE -> restart();
            default -> { }
        }
    }

    void restart() {
        resetWall();
        beginPlaying();
        narrator.clear();
        sound(SoundFX.Cue.SELECT);
    }

    private void beginPlaying() {
        setScreen(Screen.PLAYING);
        idleTime = 0;
        idleQuipPlayed = false;
    }

    private void resetWall() {
        dry = 0;
        quality = 100;
        untouched = true;
        time = 0;
        patience = 0;
        earnedPassively = 0;
        zapTimer = 0;
        nextDamageQuip = 0;
        nextDripQuip = false;
        hairdryerActive = 0;
        hairdryerCooldown = 0;
        Arrays.fill(levels, 0);
        Arrays.fill(patches, 0);
        entities.reset();
        shopNotice = "";
        noticeTime = 0;
    }

    private void setScreen(Screen next) {
        screen = next;
        screenTime = 0;
        paused = false;
        audio.setHairdryer(false);
    }

    void togglePause() {
        if (screen == Screen.PLAYING || screen == Screen.TUTORIAL) {
            paused = !paused;
            audio.setHairdryer(!paused && hairdryerActive > 0);
            sound(SoundFX.Cue.SELECT);
        }
    }
}
