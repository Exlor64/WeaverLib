package dev.weaverlib.mixin;

import dev.weaverlib.angel.GrimoireItem;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Prevents menu clicks and quick-moves from transferring the bound Grimoire into storage. */
@Mixin(AbstractContainerMenu.class)
abstract class GrimoireInventoryLockMixin {
    @Shadow @Final public NonNullList<Slot> slots;

    @Inject(method="clicked",at=@At("HEAD"),cancellable=true)
    private void weaverlib$keepGrimoireWithPlayer(int slotId,int button,ClickType clickType,Player player,
            CallbackInfo callback){
        AbstractContainerMenu menu=(AbstractContainerMenu)(Object)this;
        ItemStack carried=menu.getCarried();
        boolean carriedGrimoire=GrimoireItem.isGrimoire(carried);
        Slot clicked=slotId>=0 && slotId<slots.size()?slots.get(slotId):null;
        boolean playerSlot=clicked!=null && clicked.container==player.getInventory();
        boolean clickedGrimoire=clicked!=null && GrimoireItem.isGrimoire(clicked.getItem());

        // A cursor stack may be put back into the player's own inventory, never into a menu or onto the ground.
        if(carriedGrimoire && !playerSlot){
            callback.cancel();
            return;
        }

        // Block every way to remove a stored Grimoire, quick-move it, clone it, or throw it.
        if(clickedGrimoire && (!playerSlot || clickType==ClickType.QUICK_MOVE
                || clickType==ClickType.CLONE || clickType==ClickType.THROW)){
            callback.cancel();
            return;
        }
        if(clickType==ClickType.PICKUP_ALL && (carriedGrimoire || clickedGrimoire)){
            callback.cancel();
            return;
        }

        // Hotbar swaps target the button-indexed player slot, not the clicked menu slot.
        if(clickType==ClickType.SWAP && button>=0 && button<9
                && GrimoireItem.isGrimoire(player.getInventory().items.get(button)) && !playerSlot){
            callback.cancel();
            return;
        }
        if(clickType==ClickType.SWAP && button==40
                && GrimoireItem.isGrimoire(player.getInventory().offhand.get(0)) && !playerSlot){
            callback.cancel();
            return;
        }

        // Double-click collection can pull from any slot in the open menu.
        if(clickType==ClickType.PICKUP_ALL){
            for(Slot slot:slots){
                if(slot.container!=player.getInventory() && GrimoireItem.isGrimoire(slot.getItem())){
                    callback.cancel();
                    return;
                }
            }
        }
    }
}
