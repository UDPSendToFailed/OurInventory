package com.udpsendtofailed.ourinventory.mixin;

import com.udpsendtofailed.ourinventory.OurInventory;
import com.udpsendtofailed.ourinventory.IPlayerInventory;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    public void resetInvRefs(ServerPlayer oldPlayer, boolean alive, CallbackInfo ci) {
        // When the player respawns, 'this' is the new player object.
        // We cast 'this' to the ServerPlayer (which is an IPlayerInventory) 
        // and hook them back into the Hive Mind.
        ServerPlayer newPlayer = (ServerPlayer) (Object) this;
        ((IPlayerInventory) newPlayer.getInventory()).ourinventory$updateFrom(OurInventory.THE_COLLECTIVE);
    }
}