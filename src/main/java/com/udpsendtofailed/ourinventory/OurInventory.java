package com.udpsendtofailed.ourinventory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class OurInventory implements ModInitializer {
    public static final String MOD_ID = "ourinventory";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static volatile CollectiveState THE_COLLECTIVE = new CollectiveState();
    public static final ConcurrentHashMap<UUID, IPlayerInventory.SavedInventory> originalInventories = new ConcurrentHashMap<>();

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(this::load);
        ServerLifecycleEvents.BEFORE_SAVE.register((server, flush, force) -> save(server));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            
            // Backup private items
            originalInventories.put(player.getUUID(), ((IPlayerInventory)player.getInventory()).ourinventory$save());
            
            // Link to collective items
            ((IPlayerInventory)player.getInventory()).ourinventory$updateFrom(THE_COLLECTIVE);
            
            LOGGER.info("Player {} has connected to the shared inventory.", player.getName().getString());
        });
    }

    private void save(MinecraftServer server) {
        try {
            CompoundTag root = new CompoundTag();
            root.put("collective", THE_COLLECTIVE.toNbt(server.registryAccess()));
            Path path = server.getWorldPath(LevelResource.ROOT).resolve("ourinventory.dat");
            NbtIo.writeCompressed(root, path);
        } catch (Exception e) {
            LOGGER.error("Failed to save shared inventory data", e);
        }
    }

    private void load(MinecraftServer server) {
        Path path = server.getWorldPath(LevelResource.ROOT).resolve("ourinventory.dat");
        if (!Files.exists(path)) {
            THE_COLLECTIVE = new CollectiveState();
            return;
        }
        try {
            CompoundTag nbt = NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap());
            CompoundTag collectiveNbt = nbt.getCompound("collective").orElseThrow();
            THE_COLLECTIVE = CollectiveState.fromNbt(server.registryAccess(), collectiveNbt);
        } catch (Exception e) {
            LOGGER.error("Failed to load shared inventory data", e);
            THE_COLLECTIVE = new CollectiveState();
        }
    }
    
    public static void restorePlayer(Player player) {
        var original = originalInventories.get(player.getUUID());
        if (original != null) {
            ((IPlayerInventory)player.getInventory()).ourinventory$restore(original);
        }
    }
}