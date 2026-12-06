package dev.weaverlib.angel;

import dev.weaverlib.compat.NeoVitaeCompatibility;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Timed, server-authoritative transfers for the sentient Grimoire. */
final class GrimoireWander {
    private static final System.Logger LOGGER = System.getLogger(GrimoireWander.class.getName());
    private static final long MIN_BASE_TICKS = 15L * 60 * 20;
    private static final long MAX_BASE_TICKS = 60L * 60 * 20;
    private static final long MIN_REDUCED_TICKS = 60L * 20;
    private static final long MAX_ANIMA = 10_000_000L;
    private static final String TX_SOURCE = "Source";
    private static final String TX_TARGET = "Target";
    private static final String TX_ITEM = "Item";
    private static final WeakHashMap<MinecraftServer, UUID> CURRENT_HOLDER = new WeakHashMap<>();
    private static final WeakHashMap<MinecraftServer, Boolean> INITIAL_OFFLINE_SCAN = new WeakHashMap<>();

    private GrimoireWander() {}

    static void register() {
        NeoForge.EVENT_BUS.addListener(GrimoireWander::tick);
        NeoForge.EVENT_BUS.addListener(GrimoireWander::playerLoggedOut);
    }

    private static void playerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && GrimoireItem.hasGrimoire(player)) {
            CURRENT_HOLDER.put(player.getServer(), player.getUUID());
        }
    }

    static void startCycle(ItemStack book, long now) {
        long base = ThreadLocalRandom.current().nextLong(MIN_BASE_TICKS, MAX_BASE_TICKS + 1);
        GrimoireItem.setWanderCycle(book, now, base);
    }

    static boolean exceedsAnimaLimit(UUID playerId) {
        return NeoVitaeCompatibility.animaAmount(playerId) > MAX_ANIMA;
    }

    private static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        long now = server.overworld().getGameTime();
        if (Math.floorMod(now, 20) != 0) return;
        if (hasPendingTransfer(server)) {
            if (!finishPendingTransfer(server)) return;
        }

        List<ServerPlayer> onlineHolders = server.getPlayerList().getPlayers().stream()
            .filter(GrimoireItem::hasGrimoire).toList();
        if (onlineHolders.size() > 1) {
            LOGGER.log(System.Logger.Level.ERROR,
                "Multiple players carry a Grimoire; automatic wandering is paused to prevent duplication.");
            return;
        }

        ServerPlayer onlineOwner = onlineHolders.isEmpty() ? null : onlineHolders.getFirst();
        UUID ownerId;
        OfflinePlayer offlineOwner = null;
        ItemStack book;
        if (onlineOwner != null) {
            ownerId = onlineOwner.getUUID();
            CURRENT_HOLDER.put(server, ownerId);
            book = GrimoireItem.inventoryBook(onlineOwner);
        } else {
            ownerId = CURRENT_HOLDER.get(server);
            if (ownerId == null) {
                if (INITIAL_OFFLINE_SCAN.getOrDefault(server, false)) return;
                INITIAL_OFFLINE_SCAN.put(server, true);
                ownerId = findOfflineHolder(server);
                if (ownerId == null) return;
                CURRENT_HOLDER.put(server, ownerId);
            }
            if (server.getPlayerList().getPlayer(ownerId) != null) {
                CURRENT_HOLDER.remove(server);
                return;
            }
            offlineOwner = readOfflinePlayer(server, ownerId);
            if (offlineOwner == null || offlineOwner.bookIndex < 0) {
                CURRENT_HOLDER.remove(server);
                return;
            }
            book = offlineOwner.book;
        }

        if (book.isEmpty() || GrimoireSpeech.isWhitelisted(ownerId)) return;
        long anima = NeoVitaeCompatibility.animaAmount(ownerId);
        if (GrimoireItem.wanderStarted(book) <= 0 || GrimoireItem.wanderBaseDuration(book) <= 0) {
            startCycle(book, now);
            if (onlineOwner != null) {
                onlineOwner.getInventory().setChanged();
            } else if (!writeBookToOfflinePlayer(server, offlineOwner, book)) {
                LOGGER.log(System.Logger.Level.WARNING,
                    "Could not initialize the Grimoire's travel timer for offline player " + ownerId);
                return;
            }
        }

        long base = GrimoireItem.wanderBaseDuration(book);
        double animaFactor = Math.max(0.0, 1.0 - Math.min(anima, MAX_ANIMA) / (double) MAX_ANIMA);
        long stay = Math.max(MIN_REDUCED_TICKS, Math.round(base * animaFactor));
        boolean due = anima > MAX_ANIMA || now - GrimoireItem.wanderStarted(book) >= stay;
        if (!due) return;

        List<Target> targets = eligibleTargets(server, ownerId);
        if (targets.isEmpty()) return;
        Collections.shuffle(targets);
        for (Target target : targets) {
            ItemStack moved = book.copy();
            startCycle(moved, now);
            if (startTransfer(server, ownerId, target, moved)) {
                CURRENT_HOLDER.put(server, target.id);
                return;
            }
        }
    }

    private static List<Target> eligibleTargets(MinecraftServer server, UUID currentOwner) {
        List<Target> candidates = new ArrayList<>();
        Set<UUID> onlineIds = new HashSet<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            onlineIds.add(player.getUUID());
            if (player.getUUID().equals(currentOwner) || !player.isAlive() || player.isSpectator()
                    || GrimoireItem.hasGrimoire(player) || !hasInventoryRoom(player)
                    || NeoVitaeCompatibility.animaAmount(player.getUUID()) > MAX_ANIMA) continue;
            candidates.add(new Target(player.getUUID(), player, null));
        }

        Path directory = server.getWorldPath(LevelResource.PLAYER_DATA_DIR);
        if (!Files.isDirectory(directory)) return candidates;
        try (var paths = Files.list(directory)) {
            for (Path file : paths.filter(GrimoireWander::isPlayerDataFile).toList()) {
                UUID id = uuidFromFile(file);
                if (id == null || id.equals(currentOwner) || onlineIds.contains(id)
                        || NeoVitaeCompatibility.animaAmount(id) > MAX_ANIMA) continue;
                OfflinePlayer player = readOfflinePlayer(server, id, file);
                if (player == null || player.bookIndex >= 0 || player.freeSlot < 0) continue;
                candidates.add(new Target(id, null, player));
            }
        } catch (IOException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Could not inspect offline player inventories for the Grimoire", exception);
        }
        return candidates;
    }

    private static boolean hasInventoryRoom(ServerPlayer player) {
        return player.getInventory().items.stream().anyMatch(ItemStack::isEmpty);
    }

    private static boolean startTransfer(MinecraftServer server, UUID source, Target target, ItemStack book) {
        if (GrimoireItem.wanderIdentity(book).isEmpty()) startCycle(book, server.overworld().getGameTime());
        Tag saved = book.saveOptional(server.registryAccess());
        if (!(saved instanceof CompoundTag itemTag)) return false;
        CompoundTag journal = new CompoundTag();
        journal.putUUID(TX_SOURCE, source);
        journal.putUUID(TX_TARGET, target.id);
        journal.put(TX_ITEM, itemTag.copy());
        try {
            writeAtomic(journalPath(server), journal);
            return finishPendingTransfer(server);
        } catch (IOException exception) {
            LOGGER.log(System.Logger.Level.ERROR, "Could not save the Grimoire transfer record", exception);
            return false;
        }
    }

    private static boolean hasPendingTransfer(MinecraftServer server) {
        return Files.isRegularFile(journalPath(server));
    }

    private static boolean finishPendingTransfer(MinecraftServer server) {
        Path journalFile = journalPath(server);
        CompoundTag journal;
        try {
            journal = NbtIo.readCompressed(journalFile, NbtAccounter.unlimitedHeap());
        } catch (IOException exception) {
            LOGGER.log(System.Logger.Level.ERROR, "Could not read the pending Grimoire transfer record", exception);
            return false;
        }
        if (!journal.hasUUID(TX_SOURCE) || !journal.hasUUID(TX_TARGET)
                || !journal.contains(TX_ITEM, Tag.TAG_COMPOUND)) {
            LOGGER.log(System.Logger.Level.ERROR,
                "The pending Grimoire transfer record is malformed; automatic transfers are paused.");
            return false;
        }
        UUID source = journal.getUUID(TX_SOURCE);
        UUID target = journal.getUUID(TX_TARGET);
        CompoundTag itemTag = journal.getCompound(TX_ITEM).copy();
        ItemStack book = ItemStack.parseOptional(server.registryAccess(), itemTag);
        if (!GrimoireItem.isGrimoire(book)) {
            LOGGER.log(System.Logger.Level.ERROR, "The pending Grimoire transfer record did not contain a Grimoire.");
            return false;
        }
        String identity = GrimoireItem.wanderIdentity(book);
        if (identity.isEmpty()) {
            LOGGER.log(System.Logger.Level.ERROR, "The pending Grimoire transfer has no identity token.");
            return false;
        }

        if (!removeFromPlayer(server, source, identity)) return false;
        if (!deliverToPlayer(server, target, itemTag, identity)) return false;
        try {
            Files.deleteIfExists(journalFile);
            CURRENT_HOLDER.put(server, target);
            return true;
        } catch (IOException exception) {
            LOGGER.log(System.Logger.Level.WARNING,
                "The Grimoire transfer completed but its journal could not be cleared", exception);
            return true;
        }
    }

    private static boolean removeFromPlayer(MinecraftServer server, UUID id, String identity) {
        ServerPlayer online = server.getPlayerList().getPlayer(id);
        if (online != null) {
            ItemStack existing = GrimoireItem.inventoryBook(online);
            if (!existing.isEmpty() && !identity.equals(GrimoireItem.wanderIdentity(existing))) return false;
            if (!existing.isEmpty()) GrimoireItem.removeInventoryBook(online, identity);
            server.getPlayerList().saveAll();
            return true;
        }
        Path file = playerDataFile(server, id);
        if (!Files.isRegularFile(file)) return true;
        OfflinePlayer offline = readOfflinePlayer(server, id, file);
        if (offline == null) return false;
        if (offline.bookIndex < 0) return true;
        if (!identity.equals(GrimoireItem.wanderIdentity(offline.book))) return false;
        offline.inventory.remove(offline.bookIndex);
        try {
            saveOfflinePlayer(offline);
            return true;
        } catch (IOException exception) {
            LOGGER.log(System.Logger.Level.ERROR,
                "Could not remove the Grimoire from offline player's inventory " + id, exception);
            return false;
        }
    }

    private static boolean deliverToPlayer(MinecraftServer server, UUID id, CompoundTag itemTag, String identity) {
        ServerPlayer online = server.getPlayerList().getPlayer(id);
        if (online != null) {
            ItemStack existing = GrimoireItem.inventoryBook(online);
            if (!existing.isEmpty()) return identity.equals(GrimoireItem.wanderIdentity(existing));
            if (!hasInventoryRoom(online)) return false;
            ItemStack offered = ItemStack.parseOptional(server.registryAccess(), itemTag.copy());
            if (offered.isEmpty()) return false;
            online.getInventory().add(offered);
            if (!offered.isEmpty()) return false;
            online.getInventory().setChanged();
            online.containerMenu.broadcastChanges();
            server.getPlayerList().saveAll();
            return true;
        }

        OfflinePlayer offline = readOfflinePlayer(server, id);
        if (offline == null) return false;
        if (offline.bookIndex >= 0) {
            return identity.equals(GrimoireItem.wanderIdentity(offline.book));
        }
        if (offline.freeSlot < 0) return false;
        CompoundTag inventoryEntry = itemTag.copy();
        inventoryEntry.putByte("Slot", (byte) offline.freeSlot);
        offline.inventory.add(inventoryEntry);
        try {
            saveOfflinePlayer(offline);
            return true;
        } catch (IOException exception) {
            LOGGER.log(System.Logger.Level.ERROR,
                "Could not deliver the Grimoire to offline player's inventory " + id, exception);
            return false;
        }
    }

    private static UUID findOfflineHolder(MinecraftServer server) {
        Path directory = server.getWorldPath(LevelResource.PLAYER_DATA_DIR);
        if (!Files.isDirectory(directory)) return null;
        Set<UUID> onlineIds = new HashSet<>();
        server.getPlayerList().getPlayers().forEach(player -> onlineIds.add(player.getUUID()));
        UUID found = null;
        try (var paths = Files.list(directory)) {
            for (Path file : paths.filter(GrimoireWander::isPlayerDataFile).toList()) {
                UUID id = uuidFromFile(file);
                if (id == null || onlineIds.contains(id)) continue;
                OfflinePlayer data = readOfflinePlayer(server, id, file);
                if (data == null || data.bookIndex < 0) continue;
                if (found != null && !found.equals(id)) {
                    LOGGER.log(System.Logger.Level.ERROR,
                        "Multiple offline Grimoire copies were found; automatic wandering is paused.");
                    return null;
                }
                found = id;
            }
        } catch (IOException exception) {
            LOGGER.log(System.Logger.Level.WARNING,
                "Could not locate the Grimoire in offline player inventories", exception);
        }
        return found;
    }

    private static OfflinePlayer readOfflinePlayer(MinecraftServer server, UUID id) {
        Path file = playerDataFile(server, id);
        return readOfflinePlayer(server, id, file);
    }

    private static Path playerDataFile(MinecraftServer server, UUID id) {
        return server.getWorldPath(LevelResource.PLAYER_DATA_DIR).resolve(id + ".dat");
    }

    private static OfflinePlayer readOfflinePlayer(MinecraftServer server, UUID id, Path file) {
        if (!Files.isRegularFile(file)) return null;
        try {
            CompoundTag root = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
            ListTag inventory = root.getList("Inventory", Tag.TAG_COMPOUND);
            boolean[] usedSlots = new boolean[36];
            int bookIndex = -1;
            ItemStack book = ItemStack.EMPTY;
            for (int i = 0; i < inventory.size(); i++) {
                CompoundTag itemTag = inventory.getCompound(i);
                int slot = itemTag.getByte("Slot");
                if (slot >= 0 && slot < usedSlots.length) usedSlots[slot] = true;
                if ("weaverlib:grimoire".equals(itemTag.getString("id"))) {
                    ItemStack parsed = ItemStack.parseOptional(server.registryAccess(), itemTag);
                    if (GrimoireItem.isGrimoire(parsed)) {
                        bookIndex = i;
                        book = parsed;
                    }
                }
            }
            int freeSlot = -1;
            for (int i = 0; i < usedSlots.length; i++) {
                if (!usedSlots[i]) { freeSlot = i; break; }
            }
            return new OfflinePlayer(id, file, root, inventory, bookIndex, book, freeSlot);
        } catch (IOException | RuntimeException exception) {
            LOGGER.log(System.Logger.Level.WARNING, "Could not read offline player inventory " + id, exception);
            return null;
        }
    }

    private static void saveOfflinePlayer(OfflinePlayer player) throws IOException {
        player.root.put("Inventory", player.inventory);
        writeAtomic(player.file, player.root);
    }

    private static boolean writeBookToOfflinePlayer(MinecraftServer server, OfflinePlayer player, ItemStack book) {
        if (player.bookIndex < 0) return false;
        Tag serialized = book.saveOptional(server.registryAccess());
        if (!(serialized instanceof CompoundTag itemTag)) return false;
        itemTag.putByte("Slot", player.inventory.getCompound(player.bookIndex).getByte("Slot"));
        player.inventory.set(player.bookIndex, itemTag);
        try {
            saveOfflinePlayer(player);
            return true;
        } catch (IOException exception) {
            LOGGER.log(System.Logger.Level.ERROR, "Could not save Grimoire timer for offline player " + player.id,
                exception);
            return false;
        }
    }

    private static boolean isPlayerDataFile(Path file) {
        String name = file.getFileName().toString();
        return name.endsWith(".dat") && !name.endsWith(".dat_old") && uuidFromFile(file) != null;
    }

    private static UUID uuidFromFile(Path file) {
        String name = file.getFileName().toString();
        if (!name.endsWith(".dat") || name.endsWith(".dat_old")) return null;
        try { return UUID.fromString(name.substring(0, name.length() - 4)); }
        catch (IllegalArgumentException ignored) { return null; }
    }

    private static Path journalPath(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("data/weaverlib_grimoire_hop.nbt");
    }

    private static void writeAtomic(Path target, CompoundTag tag) throws IOException {
        Files.createDirectories(target.getParent());
        Path temporary = Files.createTempFile(target.getParent(), "grimoire-", ".tmp");
        try {
            NbtIo.writeCompressed(tag, temporary);
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private record Target(UUID id, ServerPlayer online, OfflinePlayer offline) {}

    private record OfflinePlayer(UUID id, Path file, CompoundTag root, ListTag inventory,
            int bookIndex, ItemStack book, int freeSlot) {}
}
