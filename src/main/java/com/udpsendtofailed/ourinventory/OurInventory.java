package com.udpsendtofailed.ourinventory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class OurInventory implements ModInitializer {
    public static final String MOD_ID = "ourinventory";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static CollectiveState THE_COLLECTIVE = new CollectiveState();
    public static final ConcurrentHashMap<UUID, IPlayerInventory.SavedInventory> originalInventories = new ConcurrentHashMap<>();

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(this::load);
        ServerLifecycleEvents.BEFORE_SAVE.register((server, flush, force) -> save(server));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            
            // Backup private items
            originalInventories.put(player.getUuid(), ((IPlayerInventory)player.getInventory()).ourinventory$save());
            
            // Link to collective items
            ((IPlayerInventory)player.getInventory()).ourinventory$updateFrom(THE_COLLECTIVE);
            
            LOGGER.info("Player {} has connected to the shared inventory.", player.getName().getString());
        });
    }

    private void save(MinecraftServer server) {
        try {
            NbtCompound root = new NbtCompound();
            root.put("collective", THE_COLLECTIVE.toNbt(server.getRegistryManager()));
            Path path = server.getSavePath(WorldSavePath.ROOT).resolve("ourinventory.dat");
            NbtIo.writeCompressed(root, path);
        } catch (Exception e) {
            LOGGER.error("Failed to save shared inventory data", e);
        }
    }

    private void load(MinecraftServer server) {
        Path path = server.getSavePath(WorldSavePath.ROOT).resolve("ourinventory.dat");
        if (!Files.exists(path)) {
            THE_COLLECTIVE = new CollectiveState();
            return;
        }
        try {
            NbtCompound nbt = NbtIo.readCompressed(path, NbtSizeTracker.ofUnlimitedBytes());
            NbtCompound collectiveNbt = nbt.getCompound("collective").orElseThrow();
            THE_COLLECTIVE = CollectiveState.fromNbt(server.getRegistryManager(), collectiveNbt);
        } catch (Exception e) {
            LOGGER.error("Failed to load shared inventory data", e);
            THE_COLLECTIVE = new CollectiveState();
        }
    }
    
    public static void restorePlayer(PlayerEntity player) {
        var original = originalInventories.get(player.getUuid());
        if (original != null) {
            ((IPlayerInventory)player.getInventory()).ourinventory$restore(original);
        }
    }
}