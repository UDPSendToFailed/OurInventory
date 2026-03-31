package com.udpsendtofailed.ourinventory.mixin;

import com.udpsendtofailed.ourinventory.OurInventory;

import net.minecraft.server.players.PlayerList;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public class PlayerManagerMixin {
    @Inject(method = "remove", at = @At("TAIL"))
    void removeOriginalInvOnDisconnect(ServerPlayer player, CallbackInfo ci) {
        OurInventory.originalInventories.remove(player.getUUID());
    }
}