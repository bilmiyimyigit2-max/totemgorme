package com.totemgorme;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public final class TotemCounter {
    private TotemCounter() {}

    public static int countInInventory(PlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        int total = 0;
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!stack.isEmpty() && stack.isOf(Items.TOTEM_OF_UNDYING)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    public static Text withTotemSuffix(Text original, int totems) {
        return original.copy().append(Text.literal(" " + totems));
    }
}
