package dev.weaverlib.angel;

import dev.weaverlib.PaladinRestrictions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Payment entry points and the active per-spell mastery context. */
public final class AngelicCasting {
    private static final class SpellCast {
        final ServerPlayer player;
        final int spell;
        final int level;
        boolean progressed;

        SpellCast(ServerPlayer player, int spell) {
            this.player = player;
            this.spell = spell;
            this.level = GrimoireItem.angelic(player)?1:AngelSpellProgression.level(player, spell);
        }
    }
    private static final ThreadLocal<SpellCast> CURRENT = new ThreadLocal<>();

    private AngelicCasting() {}

    static void withSpell(ServerPlayer player, int spell, Runnable action) {
        SpellCast old = CURRENT.get();
        CURRENT.set(new SpellCast(player, spell));
        try {
            action.run();
        } finally {
            if (old == null) CURRENT.remove(); else CURRENT.set(old);
        }
    }

    public static boolean ready(ServerPlayer p) {
        if(GrimoireItem.angelic(p))return p.isAlive() && !p.isSpectator()
            && !PaladinRestrictions.blocked(p)
            && !dev.weaverlib.essentia.EssentiaInfusion.hasImbuement(p);
        return !dev.weaverlib.essentia.EssentiaInfusion.hasImbuement(p)
            && (DivineScroll.active(p) ? p.isAlive() && !p.isSpectator()
                : AngelicCastingRules.allowed(Angels.rank(p), p.isAlive(), p.isSpectator(), PaladinRestrictions.blocked(p)));
    }

    public static double power(Player p) {
        double base = AngelicCastingRules.multiplier(Angels.transformed(p));
        if(p instanceof ServerPlayer server && GrimoireItem.angelic(server))base=AngelicCastingRules.multiplier(false);
        if (p instanceof ServerPlayer server) {
            var stored = DivineScroll.current(server);
            if (stored != null) base = stored.power();
        }
        SpellCast cast = current(p);
        return cast == null ? base : base * AngelSpellProgression.strength(cast.level);
    }

    static double basePower(ServerPlayer player) {
        if(GrimoireItem.angelic(player))return AngelicCastingRules.multiplier(false);
        var stored = DivineScroll.current(player);
        return stored == null ? AngelicCastingRules.multiplier(Angels.transformed(player)) : stored.power();
    }

    static double availableGrace(ServerPlayer player){
        if(GrimoireItem.angelic(player))return GrimoireItem.grace(GrimoireItem.heldStack(player));
        return Angels.energy(player);
    }

    static int rank(ServerPlayer p) {
        if(GrimoireItem.angelic(p))return 3;
        var s = DivineScroll.current(p);
        return s == null ? Angels.rank(p) : s.rank();
    }

    static boolean canPay(ServerPlayer p, double base) {
        return canPay(p, base, power(p));
    }

    static boolean canPay(ServerPlayer p, double base, double strength) {
        if (!ready(p)) return false;
        double reduced = discountedCost(p, base);
        if(GrimoireItem.angelic(p))return GrimoireItem.canPayGrace(p,
            AngelItems.cost(p,AngelicCastingRules.scaled(reduced,basePower(p))));
        return DivineScroll.active(p) ? DivineScroll.payment(p, reduced, false)
            : AngelFuel.pay(p, AngelicCastingRules.scaled(reduced, basePower(p)), false);
    }

    static boolean pay(ServerPlayer p, double base) {
        return pay(p, base, power(p));
    }

    static boolean pay(ServerPlayer p, double base, double strength) {
        if (!ready(p)) return false;
        double reduced = discountedCost(p, base);
        boolean paid = GrimoireItem.angelic(p)
            ? GrimoireItem.payGrace(p,AngelItems.cost(p,AngelicCastingRules.scaled(reduced,basePower(p))),true)
            : DivineScroll.active(p) ? DivineScroll.payment(p, reduced, true)
            : AngelFuel.pay(p, AngelicCastingRules.scaled(reduced, basePower(p)), true);
        if (paid) {
            DivineScroll.paid(p);
            awardCast(p);
        }
        return paid;
    }

    /** Applies the spell's mastery discount to ongoing Grace payments made by its effect. */
    static boolean payForSpell(ServerPlayer p, int spell, double base, double strength) {
        if (!ready(p)) return false;
        int level = currentLevel(p, spell);
        double reduced = base * AngelSpellProgression.graceCostMultiplier(level);
        if(GrimoireItem.angelic(p))return GrimoireItem.payGrace(p,
            AngelItems.cost(p,AngelicCastingRules.scaled(reduced,basePower(p))),true);
        return DivineScroll.active(p) ? DivineScroll.payment(p, reduced, true)
            : AngelFuel.pay(p, AngelicCastingRules.scaled(reduced, basePower(p)), true);
    }

    private static double discountedCost(ServerPlayer player, double base) {
        SpellCast cast = current(player);
        return cast == null ? base : base * AngelSpellProgression.graceCostMultiplier(cast.level);
    }

    static int currentLevel(ServerPlayer player, int spell) {
        if(GrimoireItem.angelic(player))return 1;
        SpellCast cast = current(player);
        return cast != null && cast.spell == spell ? cast.level : AngelSpellProgression.level(player, spell);
    }

    static double mastery(ServerPlayer player, int spell) {
        return AngelSpellProgression.strength(currentLevel(player, spell));
    }

    static double graceCostMultiplier(ServerPlayer player, int spell) {
        return AngelSpellProgression.graceCostMultiplier(currentLevel(player, spell));
    }

    private static SpellCast current(Player player) {
        SpellCast cast = CURRENT.get();
        return cast != null && cast.player == player ? cast : null;
    }

    private static void awardCast(ServerPlayer player) {
        if(GrimoireItem.angelic(player))return;
        SpellCast cast = current(player);
        if (cast != null && !cast.progressed) {
            cast.progressed = true;
            AngelSpellProgression.used(player, cast.spell);
        }
    }

    static void successfulUse(ServerPlayer player) {
        awardCast(player);
    }

    static void remember(ServerPlayer p, String effect) {
        Angels.data(p).putDouble("SpellPower_" + effect, power(p));
        Angels.data(p).putBoolean("SpellTome_" + effect, GrimoireItem.angelic(p));
        DivineScroll.rememberEffect(p, effect);
    }

    static double remembered(ServerPlayer p, String effect) {
        var data = Angels.data(p);
        return data.contains("SpellPower_" + effect) ? Math.clamp(data.getDouble("SpellPower_" + effect), 0, 1) : 1;
    }

    static boolean rememberedTome(ServerPlayer p, String effect) {
        return Angels.data(p).getBoolean("SpellTome_" + effect);
    }
}
