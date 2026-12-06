package dev.weaverlib.angel;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Configurable, infrequent observations and admin-directed speech from the carried Grimoire. */
final class GrimoireSpeech {
    private static final String NEXT_LINE="weaverlib_grimoire_next_line";
    private static final long MIN_INTERVAL_TICKS=20L*60*10;
    private static final long MAX_INTERVAL_TICKS=20L*60*60;
    private static final List<String> DEFAULT_QUOTES=List.of(
        "This place feels older than it looks.",
        "The water is keeping a secret.",
        "The rain has an unpleasant rhythm.",
        "The earth is listening from below.",
        "The dark feels crowded tonight."
    );
    private static final ModConfigSpec CONFIG;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> QUOTES;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> WHITELIST;

    static {
        var builder=new ModConfigSpec.Builder();
        QUOTES=builder.comment("Random ambient things the Grimoire may say while a player is holding it.",
            "The next quote is selected at a random interval between 10 and 60 minutes.",
            "An empty list disables configured lines; context-specific observations may still be used.")
            .defineList("ambientQuotes",DEFAULT_QUOTES,value->value instanceof String text
                && !text.isBlank() && text.length()<=512);
        WHITELIST=builder.comment("Player UUIDs the Grimoire will not leave automatically.",
            "A whitelisted holder keeps it until an administrator manually transfers it.")
            .defineList("whitelistedPlayers",List.of(),GrimoireSpeech::isUuid);
        CONFIG=builder.build();
    }

    private GrimoireSpeech() {}

    static void register(ModContainer container){
        container.registerConfig(ModConfig.Type.SERVER,CONFIG,"weaverlib-grimoire-server.toml");
        NeoForge.EVENT_BUS.addListener(GrimoireSpeech::tick);
        NeoForge.EVENT_BUS.addListener(GrimoireSpeech::commands);
    }

    private static void tick(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || player.tickCount%20!=0
                || !GrimoireItem.holding(player))return;
        long now=player.serverLevel().getGameTime();
        var data=player.getPersistentData();
        if(!data.contains(NEXT_LINE)){
            data.putLong(NEXT_LINE,now+nextInterval(player));
            return;
        }
        if(now<data.getLong(NEXT_LINE))return;

        List<String> lines=new ArrayList<>(QUOTES.get());
        if(player.isInWater() || player.isUnderWater())lines.add("The water is keeping a secret.");
        if(player.serverLevel().isRainingAt(player.blockPosition()))lines.add("The rain has an unpleasant rhythm.");
        if(player.getY()<55)lines.add("The earth is listening from below.");
        if(!player.serverLevel().isDay())lines.add("The dark feels crowded tonight.");
        if(!lines.isEmpty()){
            String line=lines.get(player.getRandom().nextInt(lines.size()));
            player.sendSystemMessage(asGrimoireMessage(line));
        }
        data.putLong(NEXT_LINE,now+nextInterval(player));
    }

    private static long nextInterval(ServerPlayer player){
        return MIN_INTERVAL_TICKS+player.getRandom().nextInt((int)(MAX_INTERVAL_TICKS-MIN_INTERVAL_TICKS+1));
    }

    static Component asGrimoireMessage(String message){
        return Component.literal("Grimoire: ").withStyle(ChatFormatting.DARK_PURPLE,ChatFormatting.ITALIC)
            .append(Component.literal(message).withStyle(ChatFormatting.ITALIC));
    }

    static boolean isWhitelisted(UUID playerId) {
        return WHITELIST.get().contains(playerId.toString());
    }

    private static void commands(RegisterCommandsEvent event){
        event.getDispatcher().register(Commands.literal("weavergrimoire")
            .requires(source->source.hasPermission(2))
            .then(Commands.literal("say")
                .then(Commands.argument("message",StringArgumentType.greedyString())
                    .executes(context->{
                        String message=StringArgumentType.getString(context,"message");
                        List<ServerPlayer> bearers=context.getSource().getServer().getPlayerList().getPlayers()
                            .stream().filter(GrimoireItem::hasGrimoire).toList();
                        if(bearers.isEmpty()){
                            context.getSource().sendFailure(Component.literal("No online player is carrying the Grimoire."));
                            return 0;
                        }
                        Component line=asGrimoireMessage(message);
                        bearers.forEach(player->player.sendSystemMessage(line));
                        context.getSource().sendSuccess(()->Component.literal("Sent the Grimoire's message to "
                            +bearers.size()+" player(s)."),false);
                        return bearers.size();
                    })))
            .then(Commands.literal("transfer")
                .executes(context->{
                    List<ServerPlayer> bearers=context.getSource().getServer().getPlayerList().getPlayers()
                        .stream().filter(GrimoireItem::hasGrimoire).toList();
                    if(bearers.isEmpty()){
                        context.getSource().sendFailure(Component.literal("No online player is carrying the Grimoire."));
                        return 0;
                    }
                    if(bearers.size()!=1){
                        context.getSource().sendFailure(Component.literal("Multiple players carry a Grimoire. Specify which holder: /weavergrimoire transfer <holder>"));
                        return 0;
                    }
                    return transfer(context.getSource(),bearers.getFirst());
                })
                .then(Commands.literal("to")
                    .then(Commands.argument("recipient",EntityArgument.player())
                        .executes(context->transferToUniqueHolder(context.getSource(),
                            EntityArgument.getPlayer(context,"recipient")))))
                .then(Commands.argument("holder",EntityArgument.player())
                    .executes(context->transfer(context.getSource(),EntityArgument.getPlayer(context,"holder")))
                    .then(Commands.argument("recipient",EntityArgument.player())
                        .executes(context->transfer(context.getSource(),
                            EntityArgument.getPlayer(context,"holder"),
                            EntityArgument.getPlayer(context,"recipient")))))));

        event.getDispatcher().register(Commands.literal("weavergrimoire")
            .requires(source->source.hasPermission(2))
            .then(Commands.literal("whitelist")
                .then(Commands.literal("add")
                    .then(Commands.argument("player",EntityArgument.player())
                        .executes(context->setWhitelisted(context.getSource(),
                            EntityArgument.getPlayer(context,"player"),true))))
                .then(Commands.literal("remove")
                    .then(Commands.argument("player",EntityArgument.player())
                        .executes(context->setWhitelisted(context.getSource(),
                            EntityArgument.getPlayer(context,"player"),false))))
                .then(Commands.literal("list")
                    .executes(context->listWhitelisted(context.getSource())))));
    }

    private static int setWhitelisted(net.minecraft.commands.CommandSourceStack source,
            ServerPlayer player,boolean add) {
        List<String> entries=new ArrayList<>(WHITELIST.get());
        String id=player.getUUID().toString();
        boolean changed=add?(!entries.contains(id)&&entries.add(id)):entries.remove(id);
        if(!changed){
            source.sendFailure(Component.literal(add?"That player is already on the Grimoire whitelist."
                :"That player is not on the Grimoire whitelist."));
            return 0;
        }
        WHITELIST.set(entries);
        CONFIG.save();
        source.sendSuccess(()->Component.literal((add?"Added ":"Removed ")+player.getGameProfile().getName()
            +(add?" to":" from")+" the Grimoire whitelist."),false);
        return 1;
    }

    private static int listWhitelisted(net.minecraft.commands.CommandSourceStack source) {
        List<String> entries=List.copyOf(WHITELIST.get());
        if(entries.isEmpty()){
            source.sendSuccess(()->Component.literal("The Grimoire whitelist is empty."),false);
            return 0;
        }
        List<String> names=new ArrayList<>();
        for(String entry:entries){
            try{
                UUID id=UUID.fromString(entry);
                names.add(source.getServer().getProfileCache().get(id)
                    .map(profile->profile.getName()+" ("+id+")").orElse(id.toString()));
            }catch(IllegalArgumentException ignored){ }
        }
        source.sendSuccess(()->Component.literal("Grimoire whitelist: "+String.join(", ",names)),false);
        return names.size();
    }

    private static boolean isUuid(Object value) {
        if(!(value instanceof String text))return false;
        try{UUID.fromString(text);return true;}catch(IllegalArgumentException ignored){return false;}
    }

    private static int transfer(net.minecraft.commands.CommandSourceStack source,ServerPlayer bearer){
        if(!GrimoireItem.hasGrimoire(bearer)){
            source.sendFailure(Component.literal(bearer.getGameProfile().getName()+" is not carrying the Grimoire."));
            return 0;
        }
        ServerPlayer recipient=GrimoireItem.transferToRandomPlayer(bearer);
        if(recipient==null){
            source.sendFailure(Component.literal("No other online player has room for the Grimoire."));
            return 0;
        }
        source.sendSuccess(()->Component.literal("The Grimoire left "+bearer.getGameProfile().getName()
            +" and chose "+recipient.getGameProfile().getName()+"."),false);
        return 1;
    }

    private static int transfer(net.minecraft.commands.CommandSourceStack source,ServerPlayer bearer,ServerPlayer recipient){
        if(bearer==recipient){
            source.sendFailure(Component.literal("The Grimoire is already with that player."));
            return 0;
        }
        if(!GrimoireItem.hasGrimoire(bearer)){
            source.sendFailure(Component.literal(bearer.getGameProfile().getName()+" is not carrying the Grimoire."));
            return 0;
        }
        if(GrimoireItem.hasGrimoire(recipient)){
            source.sendFailure(Component.literal(recipient.getGameProfile().getName()+" already has a Grimoire."));
            return 0;
        }
        if(!GrimoireItem.transferToPlayer(bearer,recipient)){
            source.sendFailure(Component.literal("Could not transfer the Grimoire. Make sure the recipient has inventory space."));
            return 0;
        }
        source.sendSuccess(()->Component.literal("Transferred the Grimoire from "+bearer.getGameProfile().getName()
            +" to "+recipient.getGameProfile().getName()+"."),false);
        return 1;
    }

    private static int transferToUniqueHolder(net.minecraft.commands.CommandSourceStack source,ServerPlayer recipient){
        List<ServerPlayer> bearers=source.getServer().getPlayerList().getPlayers()
            .stream().filter(GrimoireItem::hasGrimoire).toList();
        if(bearers.isEmpty()){
            source.sendFailure(Component.literal("No online player is carrying the Grimoire."));
            return 0;
        }
        if(bearers.size()!=1){
            source.sendFailure(Component.literal("Multiple players carry a Grimoire. Specify the holder with /weavergrimoire transfer <holder> <recipient>."));
            return 0;
        }
        return transfer(source,bearers.getFirst(),recipient);
    }
}
