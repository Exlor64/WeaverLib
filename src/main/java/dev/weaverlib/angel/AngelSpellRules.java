package dev.weaverlib.angel;

/** Ordered wheel combinations and timing shared by the server and spell previews. */
public final class AngelSpellRules {
    public static final int HEALING = 0, SMITE = 1, REPEL = 2, CLEANSE = 3, CIRCLE = 4, FORGE = 5, OATH = 6, WORLD_BIND = 7, DAMOCLES = 8, SEAL = 9, SKY = 10, RETALIATION = 11, HOLY_BLAST = 12, HOLY_GROUNDS = 13;
    public static final int REFLECT = 14, HURRICANE = 15, VIS_SINK = 16, BARRICADE = 17, LIGHT = 18, ARMOR = 19, SOLAR_GATE = 20;
    public static final int BOON = 21;
    public static final int CURSE = 22;
    public static final int RETRIBUTIVE_SMITE = 23;
    public static final double HEAL_RADIUS = 3, CLEANSE_RADIUS = 3, WAVE_RADIUS = 6, SMITE_RANGE = 32;
    public static final int HEAL_TICKS = 80, CIRCLE_TICKS = 20, WAVE_TICKS = 12;
    public static final float HEAL_AMOUNT = 2, CIRCLE_DAMAGE = 8;
    private AngelSpellRules() {}

    public static int spell(int sequence, int rank) {
        if (rank < 2 || rank > 3) return -1;
        if (rank == 3) {
            int advanced = switch (sequence) {
                case 2 -> OATH; case 24 -> WORLD_BIND; case 18 -> DAMOCLES; case 5 -> SEAL;
                case 19 -> SKY; case 17 -> RETALIATION; case 15 -> HOLY_BLAST; case 7 -> HOLY_GROUNDS;
                case 8 -> REFLECT; case 6 -> HURRICANE; case 11 -> VIS_SINK; case 14 -> BARRICADE;
                case 16 -> LIGHT; case 20 -> ARMOR; case 21 -> SOLAR_GATE;
                case 22 -> BOON; // RPP
                case 23 -> CURSE; // RPR
                case 25 -> RETRIBUTIVE_SMITE; // RRP
                default -> -1;
            };
            if (advanced >= 0) return advanced;
        }
        return switch (sequence) {
            case 1 -> HEALING; // DDP
            case 4 -> SMITE;   // DPP
            case 3 -> REPEL;   // DPD
            case 9 -> CLEANSE; // PDD
            case 12 -> CIRCLE; // PPD
            case 10 -> FORGE;  // PDP
            default -> -1;
        };
    }
    public static int cost(int spell) {
        return switch (spell) {
            case HEALING, CLEANSE -> 15;
            case SMITE -> 25;
            case REPEL -> 20;
            case CIRCLE -> 35;
            case FORGE -> 8;
            case OATH, SEAL -> 40;
            case WORLD_BIND -> 100;
            case DAMOCLES -> 75;
            case SKY -> 200;
            case RETALIATION, HOLY_GROUNDS -> 60;
            case HOLY_BLAST -> 150;
            case REFLECT -> 40;
            case HURRICANE -> 60;
            case VIS_SINK -> 80;
            case BARRICADE -> 50;
            case LIGHT -> 10;
            case ARMOR -> 120;
            case SOLAR_GATE -> 75;
            case BOON -> 300;
            case CURSE -> 75;
            case RETRIBUTIVE_SMITE -> 125;
            default -> 0;
        };
    }
    public static String key(int spell) {
        return "weaverlib.angel.spell." + switch (spell) {
            case HEALING -> "healing";
            case SMITE -> "smite";
            case REPEL -> "repel";
            case CLEANSE -> "cleanse";
            case CIRCLE -> "circle";
            case FORGE -> "forge";
            case OATH -> "oath"; case WORLD_BIND -> "world_bind"; case DAMOCLES -> "damocles";
            case SEAL -> "seal"; case SKY -> "sky"; case RETALIATION -> "retaliation";
            case HOLY_BLAST -> "holy_blast"; case HOLY_GROUNDS -> "holy_grounds";
            case REFLECT -> "reflect"; case HURRICANE -> "hurricane"; case VIS_SINK -> "vis_sink";
            case BARRICADE -> "barricade"; case LIGHT -> "light"; case ARMOR -> "armor"; case SOLAR_GATE -> "solar_gate";
            case BOON -> "boon";
            case CURSE -> "curse";
            case RETRIBUTIVE_SMITE -> "retributive_smite";
            default -> "unknown";
        };
    }
    public static int smiteDamage(int rank) { return 10 * Math.clamp(rank, 1, 3); }
    public static boolean healingPulse(long age) { return age > 0 && age <= HEAL_TICKS && age % 20 == 0; }
    public static boolean circleActive(long age) { return age >= 0 && age < CIRCLE_TICKS; }
    public static double circleRadius(double age) { return .5 + 5.5 * Math.clamp(age / 10, 0, 1); }
    public static double waveRadius(double age) { return WAVE_RADIUS * Math.clamp(age / WAVE_TICKS, 0, 1); }
    public static int reducedWarp(int current, int reduction) { return Math.max(0, current - reduction); }

    /** A held stack may be partially forged; predicates only inspect payment availability. */
    public static int forgeCount(int count, java.util.function.DoublePredicate canPay) {
        int low = 0, high = Math.max(0, count);
        while (low < high) {
            int middle = low + (int)(((long)high - low + 1) / 2);
            if (canPay.test((double)middle * cost(FORGE))) low = middle;
            else high = middle - 1;
        }
        return low;
    }
}
