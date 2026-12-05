enum Upgrade {
    FAN("Desk Fan", "DESK FAN", 15, 1.68, "+0.28%/S PER LEVEL"),
    LAMP("Heat Lamp", "HEAT LAMP", 36, 1.72, "+0.65%/S PER LEVEL"),
    ZAPPER("Bug Zapper", "BUG ZAPPER", 33, 1.65, "ZAPS STUCK BUGS. LEVELS SPEED IT UP."),
    PRIMER("Self-Leveling Primer", "SELF-LEVELING", 24, 1.62, "SLOWS DRIPS AND REDUCES DRIP DAMAGE."),
    DEHUMIDIFIER("Dehumidifier", "DEHUMIDIFIER", 28, 1.66, "SHRINKS CLOUDS AND CLEARS THEM FASTER.");

    static final int MAX_LEVEL = 5;
    static final Upgrade[] ALL = values();

    final String name;
    final String card;
    final String effect;
    private final int firstCost;
    private final double costGrowth;

    Upgrade(String name, String card, int firstCost, double costGrowth, String effect) {
        this.name = name;
        this.card = card;
        this.firstCost = firstCost;
        this.costGrowth = costGrowth;
        this.effect = effect;
    }

    int cost(int currentLevel) {
        return (int) Math.ceil(firstCost * Math.pow(costGrowth, currentLevel));
    }
}
