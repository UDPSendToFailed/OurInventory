package com.udpsendtofailed.ourinventory.mixin;

import com.udpsendtofailed.ourinventory.*;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.NonNullList;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Inventory.class)
public class PlayerInventoryMixin implements IPlayerInventory {
    @Final @Shadow public Player player;
    @Mutable @Final @Shadow private NonNullList<ItemStack> items;
    @Mutable @Shadow @Final private EntityEquipment equipment;

    @Inject(method = "save", at = @At("HEAD"))
    private void preWrite(ValueOutput.TypedOutputList<ItemStackWithSlot> list, CallbackInfo ci) {
        OurInventory.restorePlayer(player);
    }

    @Inject(method = "save", at = @At("TAIL"))
    private void postWrite(ValueOutput.TypedOutputList<ItemStackWithSlot> list, CallbackInfo ci) {
        ((IPlayerInventory)this).ourinventory$updateFrom(OurInventory.THE_COLLECTIVE);
    }

    @Override
    public void ourinventory$updateFrom(CollectiveState inv) {
        this.items = inv.data.main();
        this.equipment = EquipmentProxy.wrap(inv.data.equipment(), player);
        ((LivingEntityAccessor)player).setEquipment(this.equipment);
    }

    @Override
    public SavedInventory ourinventory$save() {
        return new SavedInventory(this.items, this.equipment);
    }

    @Override
    public void ourinventory$restore(SavedInventory inventory) {
        this.items = inventory.main();
        this.equipment = inventory.equipment();
        ((LivingEntityAccessor)player).setEquipment(inventory.equipment());
    }
}