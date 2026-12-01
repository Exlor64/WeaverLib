package dev.weaverlib.angel;

import dev.weaverlib.WeaverLib;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** A persistent curse with transient penalties; shade suspends them without removing the curse. */
public final class DivineCurse extends MobEffect {
    static final String POWER="weaverlib:curse_power";
    static double strength(LivingEntity target){var data=target.getPersistentData();return data.contains(POWER)?Math.clamp(data.getDouble(POWER),.75,1):1;}
    private record Penalty(Holder<Attribute> attribute,ResourceLocation id,double amount) {}
    private static Penalty penalty(Holder<Attribute> attribute,String id,double amount) {
        return new Penalty(attribute,ResourceLocation.fromNamespaceAndPath(WeaverLib.ID,"divine_curse_"+id),amount);
    }
    private static final java.util.List<Penalty> PENALTIES=java.util.List.of(
        penalty(Attributes.ATTACK_DAMAGE,"attack",RadiantRules.CURSE_ATTACK),
        penalty(Attributes.ARMOR,"armor",RadiantRules.CURSE_ARMOR),
        penalty(Attributes.MOVEMENT_SPEED,"speed",RadiantRules.CURSE_SPEED));
    public DivineCurse(){super(MobEffectCategory.HARMFUL,0xB99854);}
    @Override public boolean shouldApplyEffectTickThisTick(int remaining,int amplifier){return true;}
    @Override public boolean applyEffectTick(LivingEntity target,int amplifier) {
        if(target.level().isClientSide)return true;
        var level=target.level();var dimension=level.dimensionType();
        BlockPos head=BlockPos.containing(target.getEyePosition());
        boolean active=RadiantRules.curseSun(dimension.hasSkyLight(),dimension.hasFixedTime(),level.getDayTime(),
            level.canSeeSky(head),level.isRaining() || level.isThundering());
        for(var penalty:PENALTIES) {
            var attribute=target.getAttribute(penalty.attribute());if(attribute==null)continue;
            if(active) {
                double amount=-penalty.amount()*strength(target);
                var existing=attribute.getModifier(penalty.id());
                if(existing==null || Math.abs(existing.amount()-amount)>.000001) {
                    attribute.removeModifier(penalty.id());attribute.addTransientModifier(new AttributeModifier(penalty.id(),amount,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                }
            }else attribute.removeModifier(penalty.id());
        }
        return true;
    }
    @Override public void onEffectStarted(LivingEntity target,int amplifier){applyEffectTick(target,amplifier);}
    @Override public void removeAttributeModifiers(AttributeMap attributes) {
        super.removeAttributeModifiers(attributes);
        for(var penalty:PENALTIES){var attribute=attributes.getInstance(penalty.attribute());if(attribute!=null)attribute.removeModifier(penalty.id());}
    }
}
