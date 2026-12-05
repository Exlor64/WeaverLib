package dev.weaverlib.angel;

import dev.weaverlib.WeaverLib;
import dev.weaverlib.PaladinRestrictions;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import java.util.Collection;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AngelProgress {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(WeaverLib.ID);
    private static final DeferredItem<PrimeToken> TOKEN = ITEMS.registerItem("prime_angel_token", PrimeToken::new,
        new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));

    private AngelProgress() {}

    static void register(IEventBus bus) {
        ITEMS.register(bus);
        NeoForge.EVENT_BUS.addListener(AngelProgress::advanced);
    }

    static boolean counted(AdvancementHolder advancement) {
        return advancement.value().display().isPresent()
            && !advancement.id().getPath().startsWith("recipes/");
    }

    public static int advancements(ServerPlayer player) {
        int completed = 0;
        for (var advancement : player.server.getAdvancements().getAllAdvancements()) {
            if (counted(advancement) && player.getAdvancements().getOrStartProgress(advancement).isDone()) {
                completed++;
            }
        }
        return completed;
    }

    public static int points(ServerPlayer player) {
        var saved=Angels.data(player);
        return AngelLevels.points(advancements(player),saved.getInt("Blessings"),saved.getInt("GrantedPoints"));
    }

    static LiteralArgumentBuilder<CommandSourceStack> commands() {
        return Commands.literal("progress").requires(source->source.hasPermission(2))
            .then(Commands.literal("add")
                .then(Commands.argument("player",EntityArgument.players())
                    .then(Commands.argument("amount",IntegerArgumentType.integer(1))
                        .executes(ctx->grant(ctx.getSource(),EntityArgument.getPlayers(ctx,"player"),IntegerArgumentType.getInteger(ctx,"amount"))))))
            .then(Commands.literal("get")
                .then(Commands.argument("player",EntityArgument.player())
                    .executes(ctx->{
                        var target=EntityArgument.getPlayer(ctx,"player");
                        ctx.getSource().sendSuccess(()->Component.literal(target.getName().getString()+": ").append(progressText(target)),false);
                        return 1;
                    })));
    }

    private static int grant(CommandSourceStack source,Collection<ServerPlayer> targets,int amount) {
        for(var target:targets) {
            var saved=Angels.data(target);
            int previous=Math.max(0,saved.getInt("GrantedPoints"));
            int updated=AngelLevels.points(previous,amount),received=updated-previous;
            saved.putInt("GrantedPoints",updated);
            refresh(target);
            int total=points(target);
            source.sendSuccess(()->Component.literal("Gave "+received+" angel progression points to "+target.getName().getString()+". Total progression: "+total+"."),true);
            if(source.getEntity()!=target)target.sendSystemMessage(Component.literal("You received "+received+" angel progression points. Total progression: "+total+"."));
            if(saved.contains("StageOverride"))source.sendSuccess(()->Component.literal("A stage override is active for "+target.getName().getString()+". Use /weaverangel stage auto "+target.getName().getString()+" to follow natural progression."),false);
        }
        return targets.size();
    }

    static void refresh(ServerPlayer player) {
        // Use the stored progression rank so temporary Neo Vitae debuffs do not look like a promotion.
        int current = Math.clamp(Angels.data(player).getInt("Rank"), 0, 3);
        if (current == 0 || Angels.data(player).contains("StageOverride")) return;
        int total = points(player);
        int rank = Math.max(current, AngelLevels.rankAt(total));
        if (rank > current) {
            Angels.data(player).putInt("Rank", rank);
            player.sendSystemMessage(Component.translatable("weaverlib.angel.promoted",
                Component.translatable("weaverlib.angel.rank." + rank), total));
        }
        Angels.sync(player);
    }

    private static void advanced(AdvancementEvent.AdvancementProgressEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && counted(event.getAdvancement())) refresh(player);
    }

    public static boolean appointPrime(ServerPlayer player) {
        if(!PaladinRestrictions.allow(player,true))return false;
        if (Angels.rank(player) == 0 && !Angels.awaken(player)) return false;
        Angels.data(player).putBoolean("Prime", true);
        ItemStack token = new ItemStack(TOKEN.get());
        CustomData.update(DataComponents.CUSTOM_DATA, token, tag -> {
            tag.putUUID("PrimeOwner", player.getUUID());
            tag.putString("PrimeName", player.getName().getString());
        });
        if (!player.getInventory().add(token)) player.drop(token, false);
        player.sendSystemMessage(Component.translatable("weaverlib.angel.prime_granted"));
        return true;
    }

    static InteractionResult bless(ItemStack token, ServerPlayer prime, ServerPlayer recipient) {
        if(!PaladinRestrictions.allow(prime,true) || !PaladinRestrictions.allow(recipient,true))return InteractionResult.FAIL;
        var binding = token.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!Angels.data(prime).getBoolean("Prime") || Angels.rank(prime) == 0
                || !binding.hasUUID("PrimeOwner") || !binding.getUUID("PrimeOwner").equals(prime.getUUID())) {
            prime.sendSystemMessage(Component.translatable("weaverlib.angel.token_bound"));
            return InteractionResult.FAIL;
        }
        if (prime == recipient || Angels.rank(recipient) == 0 || !prime.isAlive() || !recipient.isAlive()
                || prime.isSpectator() || recipient.isSpectator()) {
            prime.sendSystemMessage(Component.translatable("weaverlib.angel.bless_target"));
            return InteractionResult.FAIL;
        }
        long day = Math.floorDiv(prime.server.overworld().getDayTime(), 24000);
        var data = Angels.data(prime);
        if (!AngelLevels.dayReady(day, data.contains("LastBlessDay"), data.getLong("LastBlessDay"))) {
            prime.sendSystemMessage(Component.translatable("weaverlib.angel.bless_used"));
            return InteractionResult.FAIL;
        }
        int sourcePoints = points(prime);
        int targetPoints = points(recipient);
        if (!AngelLevels.mayBless(sourcePoints, targetPoints)) {
            prime.sendSystemMessage(Component.translatable("weaverlib.angel.bless_cap", sourcePoints));
            return InteractionResult.FAIL;
        }
        var targetData = Angels.data(recipient);
        int gained = Math.max(0, targetData.getInt("Blessings"));
        targetData.putInt("Blessings", gained + 1);
        data.putLong("LastBlessDay", day);
        refresh(recipient);
        recipient.sendSystemMessage(Component.translatable("weaverlib.angel.bless_received", prime.getDisplayName(),
            targetPoints + 1));
        prime.sendSystemMessage(Component.translatable("weaverlib.angel.bless_given", recipient.getDisplayName(),
            targetPoints + 1));
        return InteractionResult.SUCCESS;
    }

    public static void status(ServerPlayer player) {
        if(PaladinRestrictions.blocked(player))player.sendSystemMessage(Component.translatable("weaverlib.paladin_restricted"));
        player.sendSystemMessage(progressText(player));
        if (Angels.data(player).contains("StageOverride")) {
            player.sendSystemMessage(Component.translatable("weaverlib.angel.stage_override"));
        }
    }

    private static Component progressText(ServerPlayer player) {
        int completed = advancements(player);
        int bonus = Math.max(0, Angels.data(player).getInt("Blessings"));
        int granted=Math.max(0,Angels.data(player).getInt("GrantedPoints"));
        // Literal new text is readable by existing 0.2.44 clients without a language-file update.
        return Component.literal("Angel progression: "+completed+" advancements + "+bonus+" blessings + "+granted
            +" granted points = "+AngelLevels.points(completed,bonus,granted)+". Rank: ")
            .append(Component.translatable("weaverlib.angel.rank."+Angels.rank(player)));
    }
}
