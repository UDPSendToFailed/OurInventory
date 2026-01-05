package com.udpsendtofailed.ourinventory.mixin;

import com.udpsendtofailed.ourinventory.*;
import net.minecraft.entity.EntityEquipment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerEquipment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.StackWithSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.storage.WriteView;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInventory.class)
public class PlayerInventoryMixin implements IPlayerInventory {
    @Final @Shadow public PlayerEntity player;
    @Mutable @Final @Shadow private DefaultedList<ItemStack> main;
    @Mutable @Shadow @Final private EntityEquipment equipment;

    @Inject(method = "writeData", at = @At("HEAD"))
    private void preWrite(WriteView.ListAppender<StackWithSlot> list, CallbackInfo ci) {
        OurInventory.restorePlayer(player);
    }

    @Inject(method = "writeData", at = @At("TAIL"))
    private void postWrite(WriteView.ListAppender<StackWithSlot> list, CallbackInfo ci) {
        ((IPlayerInventory)this).ourinventory$updateFrom(OurInventory.THE_COLLECTIVE);
    }

    @Override
    public void ourinventory$updateFrom(CollectiveState inv) {
        this.main = inv.data.main();
        this.equipment = EquipmentProxy.wrap(inv.data.equipment(), player);
        ((LivingEntityAccessor)player).setEquipment(this.equipment);
    }

    @Override
    public void ourinventory$clear() {
        this.main = DefaultedList.ofSize(36, ItemStack.EMPTY);
        this.equipment = new PlayerEquipment(player);
    }

    @Override
    public SavedInventory ourinventory$save() {
        return new SavedInventory(this.main, this.equipment);
    }

    @Override
    public void ourinventory$restore(SavedInventory inventory) {
        this.main = inventory.main();
        this.equipment = inventory.equipment();
        ((LivingEntityAccessor)player).setEquipment(inventory.equipment());
    }
}