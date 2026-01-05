package com.udpsendtofailed.ourinventory.mixin;

import com.udpsendtofailed.ourinventory.OurInventory;
import com.udpsendtofailed.ourinventory.IPlayerInventory;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public class ServerPlayerMixin {

    @Inject(method = "copyFrom", at = @At("TAIL"))
    public void resetInvRefs(ServerPlayerEntity oldPlayer, boolean alive, CallbackInfo ci) {
        // When the player respawns, 'this' is the new player object.
        // We cast 'this' to the ServerPlayerEntity (which is an IPlayerInventory) 
        // and hook them back into the Hive Mind.
        ServerPlayerEntity newPlayer = (ServerPlayerEntity) (Object) this;
        ((IPlayerInventory) newPlayer.getInventory()).ourinventory$updateFrom(OurInventory.THE_COLLECTIVE);
    }
}