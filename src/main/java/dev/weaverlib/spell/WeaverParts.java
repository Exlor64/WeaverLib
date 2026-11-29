package dev.weaverlib.spell;

import com.leclowndu93150.thaumaturge.api.spell.behavior.AbstractEffectBehavior;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehavior;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehaviorType;
import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPartKind;
import com.mojang.serialization.MapCodec;
import dev.weaverlib.WeaverLib;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WeaverParts {
    private static final DeferredRegister<SpellBehaviorType<?>> BEHAVIORS =
        DeferredRegister.create(SpellBehaviorType.REGISTRY_KEY, WeaverLib.ID);

    private static final DeferredHolder<SpellBehaviorType<?>, SpellBehaviorType<Leap>>
        LEAP = BEHAVIORS.register("leap", () -> new SpellBehaviorType<>(SpellPartKind.EFFECT, MapCodec.unit(new Leap())));
    private static final DeferredHolder<SpellBehaviorType<?>, SpellBehaviorType<Eternal>>
        ETERNAL = BEHAVIORS.register("eternal", () -> new SpellBehaviorType<>(SpellPartKind.MODIFIER, MapCodec.unit(new Eternal())));
    private static final DeferredHolder<SpellBehaviorType<?>, SpellBehaviorType<Halt>>
        HALT = BEHAVIORS.register("halt", () -> new SpellBehaviorType<>(SpellPartKind.EFFECT, MapCodec.unit(new Halt())));
    private static final DeferredHolder<SpellBehaviorType<?>,SpellBehaviorType<Channel>> CHANNEL=
        BEHAVIORS.register("channel",()->new SpellBehaviorType<>(SpellPartKind.MODIFIER,MapCodec.unit(new Channel())));
    private static final DeferredHolder<SpellBehaviorType<?>,SpellBehaviorType<Mark>> MARK=
        BEHAVIORS.register("mark",()->new SpellBehaviorType<>(SpellPartKind.EFFECT,MapCodec.unit(new Mark())));
    private static final DeferredHolder<SpellBehaviorType<?>,SpellBehaviorType<Recall>> RECALL=
        BEHAVIORS.register("recall",()->new SpellBehaviorType<>(SpellPartKind.EFFECT,MapCodec.unit(new Recall())));
    private static final DeferredHolder<SpellBehaviorType<?>,SpellBehaviorType<Accelerate>> ACCELERATE=
        BEHAVIORS.register("accelerate",()->new SpellBehaviorType<>(SpellPartKind.EFFECT,MapCodec.unit(new Accelerate())));

    private WeaverParts() {}

    public static void register(IEventBus modBus) {
        BEHAVIORS.register(modBus);
        EternalSpells.register(modBus);
        LeapVis.register(modBus);
        WovenBlockEffects.register();
        ChannelSpells.register(modBus);
        Chronurgy.register();
    }

    private static final class Leap extends AbstractEffectBehavior {
        @Override
        public SpellBehaviorType<?> type() {
            return LEAP.get();
        }

        @Override
        protected void apply(CastContext ctx, SpellTarget target, float power, int index) {
            double impulse = Math.clamp(power * (.55 + .25 * ctx.setting("strength")), 0, 3);
            if (impulse > 0 && Double.isFinite(impulse)
                    && target.entity().orElse(null) instanceof LivingEntity living
                    && living.isAlive() && !living.isSpectator() && LeapVis.payForActivation(ctx)) {
                living.push(living.getLookAngle().scale(impulse));
                living.hurtMarked = true;
                ctx.fx().impact(ctx.part().fx(), living.getBoundingBox().getCenter(), ctx.color());
            }
        }
    }

    private record Eternal() implements SpellBehavior {
        @Override
        public SpellBehaviorType<?> type() {
            return ETERNAL.get();
        }

        @Override
        public void execute(CastContext ctx, List<SpellTarget> targets) {
            EternalSpells.activate(ctx, targets);
        }

        @Override
        public boolean standalone() {
            return false;
        }
    }

    private record Channel() implements SpellBehavior {
        @Override public SpellBehaviorType<?> type(){return CHANNEL.get();}
        @Override public void execute(CastContext ctx,List<SpellTarget> targets){ctx.proceed(targets);}
        @Override public boolean standalone(){return false;}
    }

    private static final class Halt extends AbstractEffectBehavior {
        @Override
        public SpellBehaviorType<?> type() {
            return HALT.get();
        }

        @Override
        protected void apply(CastContext ctx, SpellTarget target, float power, int index) {
            if (target.entity().orElse(null) instanceof ServerPlayer player && (EternalSpells.halt(player) | ChannelSpells.halt(player))) {
                ctx.fx().impact(ctx.part().fx(), player.getBoundingBox().getCenter(), ctx.color());
            }
        }
    }

    private static final class Mark extends AbstractEffectBehavior {
        @Override public SpellBehaviorType<?> type(){return MARK.get();}
        @Override protected boolean widens(){return false;}
        @Override protected void apply(CastContext ctx,SpellTarget target,float power,int index){SpatialSpells.mark(ctx,target,index);}
    }
    private static final class Recall extends AbstractEffectBehavior {
        @Override public SpellBehaviorType<?> type(){return RECALL.get();}
        @Override protected void apply(CastContext ctx,SpellTarget target,float power,int index){SpatialSpells.recall(ctx,target);}
    }
    private static final class Accelerate extends AbstractEffectBehavior {
        @Override public SpellBehaviorType<?> type(){return ACCELERATE.get();}
        @Override protected boolean widens(){return false;}
        @Override protected void apply(CastContext ctx,SpellTarget target,float power,int index){Chronurgy.apply(ctx,target,power);}
    }
}
