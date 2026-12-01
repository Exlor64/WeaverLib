package dev.weaverlib;

import dev.weaverlib.angel.AngelItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Creative inventory tab that collects every registered WeaverLib item. */
public final class WeaverCreativeTab {
    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WeaverLib.ID);

    private static final DeferredHolder<CreativeModeTab, CreativeModeTab> WEAVERLIB = TABS.register(
        "weaverlib", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.weaverlib.creative_tab"))
            .icon(() -> new ItemStack(AngelItems.GRIMOIRE.get()))
            .displayItems((parameters, output) -> {
                for (Item item : BuiltInRegistries.ITEM) {
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                    if (id != null && WeaverLib.ID.equals(id.getNamespace())) {
                        output.accept(item);
                    }
                }
                output.accept(dev.weaverlib.angel.GrimoireItem.creativeUnchainedStack());
            })
            .build());

    private WeaverCreativeTab() {}

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
