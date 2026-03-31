package com.udpsendtofailed.ourinventory;

import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;

import java.util.Arrays;
import java.util.List;

public class CollectiveState {
    
    public final IPlayerInventory.SavedInventory data;
    private final EquipmentSlot[] armorSlots;

    public CollectiveState() {
        this.data = new IPlayerInventory.SavedInventory(
            NonNullList.withSize(36, ItemStack.EMPTY),
            new EntityEquipment()
        );

        List<EquipmentSlot> list = Arrays.stream(EquipmentSlot.values())
                .filter(s -> s.getType() == EquipmentSlot.Type.HUMANOID_ARMOR)
                .toList();
        int max = list.stream().mapToInt(EquipmentSlot::getIndex).max().orElse(0);
        armorSlots = new EquipmentSlot[max + 1];
        for (EquipmentSlot slot : list) {
            armorSlots[slot.getIndex()] = slot;
        }
    }

    public CompoundTag toNbt(HolderLookup.Provider rm) {
        CompoundTag nbt = new CompoundTag();
        ListTag list = new ListTag();

        for (int i = 0; i < data.main().size(); ++i) {
            ItemStack stack = data.main().get(i);
            if (!stack.isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putByte("Slot", (byte) i);
                list.add(new ItemStackNbt(stack).toNbt(rm, itemTag));
            }
        }
        
        for (EquipmentSlot slot : Inventory.EQUIPMENT_SLOT_MAPPING.values()) {
            if (slot == EquipmentSlot.MAINHAND) continue;
            ItemStack stack = data.equipment().get(slot);
            if (!stack.isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                byte slotId = slot == EquipmentSlot.OFFHAND ? (byte)150 : (byte)(slot.getIndex() + 100);
                itemTag.putByte("Slot", slotId);
                list.add(new ItemStackNbt(stack).toNbt(rm, itemTag));
            }
        }
        
        nbt.put("Items", list);
        return nbt;
    }

    public static CollectiveState fromNbt(HolderLookup.Provider rm, CompoundTag nbt) {
        CollectiveState state = new CollectiveState();
        ListTag list = nbt.getList("Items").orElse(new ListTag());

        for (int i = 0; i < list.size(); i++) {
            CompoundTag compound = list.getCompoundOrEmpty(i);
            int slot = (compound.getByteOr("Slot", (byte) 0)) & 255;
            ItemStack stack = ItemStackNbt.fromNbt(rm, compound).orElse(ItemStack.EMPTY);

            if (slot >= 0 && slot < state.data.main().size()) {
                state.data.main().set(slot, stack);
            } else if (slot == 150) {
                state.data.equipment().set(EquipmentSlot.OFFHAND, stack);
            } else if (slot >= 100) {
                int armorIndex = slot - 100;
                if (armorIndex < state.armorSlots.length && state.armorSlots[armorIndex] != null) {
                    state.data.equipment().set(state.armorSlots[armorIndex], stack);
                }
            }
        }

        return state;
    }
}