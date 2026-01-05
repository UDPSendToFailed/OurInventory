package com.udpsendtofailed.ourinventory;

import net.minecraft.entity.EntityEquipment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.collection.DefaultedList;

import java.util.Arrays;
import java.util.List;

public class CollectiveState {
    
    public final IPlayerInventory.SavedInventory data;
    private final EquipmentSlot[] armorSlots;

    public CollectiveState() {
        this.data = new IPlayerInventory.SavedInventory(
            DefaultedList.ofSize(36, ItemStack.EMPTY),
            new EntityEquipment()
        );

        List<EquipmentSlot> list = Arrays.stream(EquipmentSlot.values())
                .filter(s -> s.getType() == EquipmentSlot.Type.HUMANOID_ARMOR)
                .toList();
        int max = list.stream().mapToInt(EquipmentSlot::getEntitySlotId).max().orElse(0);
        armorSlots = new EquipmentSlot[max + 1];
        for (EquipmentSlot slot : list) {
            armorSlots[slot.getEntitySlotId()] = slot;
        }
    }

    public NbtCompound toNbt(RegistryWrapper.WrapperLookup rm) {
        NbtCompound nbt = new NbtCompound();
        NbtList list = new NbtList();

        for (int i = 0; i < data.main().size(); ++i) {
            ItemStack stack = data.main().get(i);
            if (!stack.isEmpty()) {
                NbtCompound itemTag = new NbtCompound();
                itemTag.putByte("Slot", (byte) i);
                list.add(new ItemStackNbt(stack).toNbt(rm, itemTag));
            }
        }
        
        for (EquipmentSlot slot : PlayerInventory.EQUIPMENT_SLOTS.values()) {
            if (slot == EquipmentSlot.MAINHAND) continue;
            ItemStack stack = data.equipment().get(slot);
            if (!stack.isEmpty()) {
                NbtCompound itemTag = new NbtCompound();
                byte slotId = slot == EquipmentSlot.OFFHAND ? (byte)150 : (byte)(slot.getEntitySlotId() + 100);
                itemTag.putByte("Slot", slotId);
                list.add(new ItemStackNbt(stack).toNbt(rm, itemTag));
            }
        }
        
        nbt.put("Items", list);
        return nbt;
    }

    public static CollectiveState fromNbt(RegistryWrapper.WrapperLookup rm, NbtCompound nbt) {
        CollectiveState state = new CollectiveState();
        NbtList list = nbt.getList("Items").orElse(new NbtList());

        for (NbtElement element : list) {
            NbtCompound compound = (NbtCompound) element;
            int slot = (compound.getByte("Slot").orElse((byte)0)) & 255;
            ItemStack stack = ItemStackNbt.fromNbt(rm, compound).orElse(ItemStack.EMPTY);

            if (slot >= 0 && slot < state.data.main().size()) {
                state.data.main().set(slot, stack);
            } else if (slot == 150) {
                state.data.equipment().put(EquipmentSlot.OFFHAND, stack);
            } else if (slot >= 100) {
                int armorIndex = slot - 100;
                if (armorIndex < state.armorSlots.length && state.armorSlots[armorIndex] != null) {
                    state.data.equipment().put(state.armorSlots[armorIndex], stack);
                }
            }
        }

        return state;
    }
}