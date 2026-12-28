package de.fakeitem;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Merkt sich alle Fake-Items. Sie existieren nur auf deinem Client. */
public final class GhostItems {
    public static final class Ghost {
        int slot;
        final ItemStack stack;
        final int count;

        Ghost(int slot, ItemStack stack) {
            this.slot = slot;
            this.stack = stack;
            this.count = stack.getCount();
        }
    }

    static final List<Ghost> LIST = new ArrayList<>();

    /** Vergleicht das Objekt selbst, damit echte Items nie betroffen sind. */
    public static boolean isGhost(ItemStack stack) {
        for (Ghost ghost : LIST) {
            if (ghost.stack == stack) return true;
        }
        return false;
    }

    public static boolean hasSameItem(ItemStack stack) {
        for (Ghost ghost : LIST) {
            if (ItemStack.isSameItemSameComponents(ghost.stack, stack)) return true;
        }
        return false;
    }

    static boolean add(Inventory inventory, ItemStack stack) {
        int slot = freeSlot(inventory);
        if (slot < 0) return false;
        LIST.add(new Ghost(slot, stack));
        inventory.setItem(slot, stack);
        return true;
    }

    /** Setzt Fake-Items neu, wenn der Server den Slot ueberschrieben hat (auch nach dem Tod). */
    static void restore(Inventory inventory) {
        for (Ghost ghost : LIST) {
            ItemStack current = inventory.getItem(ghost.slot);
            if (current == ghost.stack) {
                if (ghost.stack.getCount() != ghost.count) ghost.stack.setCount(ghost.count);
                continue;
            }
            // Liegt dort jetzt ein echtes Item, weicht das Fake-Item aus
            if (!current.isEmpty()) {
                int free = freeSlot(inventory);
                if (free < 0) continue;
                ghost.slot = free;
            }
            ghost.stack.setCount(ghost.count);
            inventory.setItem(ghost.slot, ghost.stack);
        }
    }

    static void removeAll(Inventory inventory) {
        for (Ghost ghost : LIST) {
            if (inventory.getItem(ghost.slot) == ghost.stack) {
                inventory.setItem(ghost.slot, ItemStack.EMPTY);
            }
        }
        LIST.clear();
    }

    /** Zuerst die Hand, dann Hotbar, dann restliches Inventar. */
    private static int freeSlot(Inventory inventory) {
        int selected = inventory.getSelectedSlot();
        if (inventory.getItem(selected).isEmpty()) return selected;
        for (int i = 0; i < 36; i++) {
            if (inventory.getItem(i).isEmpty()) return i;
        }
        return -1;
    }
}
