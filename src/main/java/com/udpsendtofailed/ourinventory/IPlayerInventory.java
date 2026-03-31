package com.udpsendtofailed.ourinventory;

import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

public interface IPlayerInventory {
    default void ourinventory$updateFrom(CollectiveState inv) { throw new UnsupportedOperationException("Mixin should override"); }
    default SavedInventory ourinventory$save() { throw new UnsupportedOperationException("Mixin should override"); }
    default void ourinventory$restore(SavedInventory inventory) { throw new UnsupportedOperationException("Mixin should override"); }

    record SavedInventory(NonNullList<ItemStack> main, EntityEquipment equipment) { }
}