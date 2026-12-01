package dev.weaverlib.mixin;

import com.leclowndu93150.thaumaturge.api.spell.behavior.AbstractEffectBehavior;
import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import dev.weaverlib.spell.WovenBlockEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Run the payment bridge only after native target admission and effect-event approval. */
@Mixin(value=AbstractEffectBehavior.class,remap=false)
public abstract class BlockEffectMixin {
    @Shadow protected abstract void apply(CastContext ctx,SpellTarget target,float power,int index);

    @Redirect(method="execute",at=@At(value="INVOKE",
        target="Lcom/leclowndu93150/thaumaturge/api/spell/behavior/AbstractEffectBehavior;apply(Lcom/leclowndu93150/thaumaturge/api/spell/cast/CastContext;Lcom/leclowndu93150/thaumaturge/api/spell/cast/SpellTarget;FI)V"),require=1)
    private void weaverlib$blockPayment(AbstractEffectBehavior effect,CastContext ctx,SpellTarget target,float power,int index) {
        if(!WovenBlockEffects.apply(ctx,target,power,index))apply(ctx,target,power,index);
    }
}
