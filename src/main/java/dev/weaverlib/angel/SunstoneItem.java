package dev.weaverlib.angel;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public final class SunstoneItem extends BlockItem {
    final boolean mature;
    SunstoneItem(boolean mature){super(AngelItems.SUNSTONE_BLOCK.get(),new Item.Properties());this.mature=mature;}
    public static int charge(ItemStack s){return s.is(AngelItems.SUNSTONE.get())?DivineItemRules.SUN_TICKS:Math.clamp(s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt("SunTicks"),0,DivineItemRules.SUN_TICKS);}
    static void charge(ItemStack s,int value){var t=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();t.putInt("SunTicks",Math.clamp(value,0,DivineItemRules.SUN_TICKS));s.set(DataComponents.CUSTOM_DATA,CustomData.of(t));}
    static boolean sunlight(Level l,BlockPos pos){return l.dimensionType().hasSkyLight() && !l.dimensionType().hasFixedTime() && l.isDay() && !l.isRaining() && l.canSeeSky(pos);}
    @Override public boolean onEntityItemUpdate(ItemStack s,ItemEntity e){
        if(mature || e.level().isClientSide)return false;
        // Five sunny minutes must not race the vanilla five-minute item despawn timer.
        e.setUnlimitedLifetime();
        if(e.tickCount%20==0 && e.onGround() && sunlight(e.level(),e.blockPosition())){
            int ticks=DivineItemRules.charge(charge(s),20,true);ItemStack next=s.copy();charge(next,ticks);
            if(ticks>=DivineItemRules.SUN_TICKS){next=new ItemStack(AngelItems.SUNSTONE.get(),s.getCount());e.setExtendedLifetime();}
            e.setItem(next);
        }
        return false;
    }
    @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> l,TooltipFlag f){if(!mature){l.add(Component.translatable("weaverlib.angel.sunstone_progress",charge(s)*100/DivineItemRules.SUN_TICKS));l.add(Component.translatable("weaverlib.angel.sunstone_hint"));}}
}
