package dev.weaverlib.angel;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Rare, deliberately vague observations from a carried Grimoire. */
final class GrimoireSpeech {
    private static final String NEXT_LINE="weaverlib_grimoire_next_line";
    private GrimoireSpeech() {}

    static void register(){NeoForge.EVENT_BUS.addListener(GrimoireSpeech::tick);}

    private static void tick(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.tickCount%20!=0)return;
        boolean carried=player.getInventory().items.stream().anyMatch(stack->stack.is(AngelItems.GRIMOIRE.get()))
            || player.getOffhandItem().is(AngelItems.GRIMOIRE.get());
        if(!carried)return;
        long now=player.serverLevel().getGameTime();
        var data=player.getPersistentData();
        if(now<data.getLong(NEXT_LINE) || player.getRandom().nextInt(1200)!=0)return;
        List<String> lines=new ArrayList<>();
        if(player.isInWater() || player.isUnderWater())lines.add("The water is keeping a secret.");
        if(player.serverLevel().isRainingAt(player.blockPosition()))lines.add("The rain has an unpleasant rhythm.");
        if(player.getY()<55)lines.add("The earth is listening from below.");
        if(!player.serverLevel().isDay())lines.add("The dark feels crowded tonight.");
        if(lines.isEmpty())lines.add("This place feels older than it looks.");
        player.sendSystemMessage(Component.literal(lines.get(player.getRandom().nextInt(lines.size()))
            ).withStyle(ChatFormatting.DARK_PURPLE,ChatFormatting.ITALIC));
        data.putLong(NEXT_LINE,now+12000+player.getRandom().nextInt(12001));
    }
}
