package com.udpsendtofailed.ourinventory;

import net.minecraft.entity.EntityEquipment;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;

public interface IPlayerInventory {
    default void ourinventory$updateFrom(CollectiveState inv) { throw new UnsupportedOperationException("Mixin should override"); }
    default void ourinventory$clear() { throw new UnsupportedOperationException("Mixin should override"); }
    default SavedInventory ourinventory$save() { throw new UnsupportedOperationException("Mixin should override"); }
    default void ourinventory$restore(SavedInventory inventory) { throw new UnsupportedOperationException("Mixin should override"); }

    record SavedInventory(DefaultedList<ItemStack> main, EntityEquipment equipment) { }
}