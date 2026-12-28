package de.fakeitem.mixin;

import de.fakeitem.GhostItems;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fake-Items lassen sich im Inventar nicht bewegen und nicht wegwerfen. */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Inject(method = "handleContainerInput", at = @At("HEAD"), cancellable = true)
    private void fakeitem$click(int containerId, int slot, int button, ContainerInput input,
                                Player player, CallbackInfo ci) {
        AbstractContainerMenu menu = player.containerMenu;
        boolean blocked = slot >= 0 && slot < menu.slots.size()
                && GhostItems.isGhost(menu.slots.get(slot).getItem());

        // Zahlentasten / F ueber einem Slot
        if (input == ContainerInput.SWAP) {
            blocked |= GhostItems.isGhost(player.getInventory().getItem(button));
        }
        // Doppelklick wuerde das Fake-Item mit einsammeln
        if (input == ContainerInput.PICKUP_ALL) {
            blocked |= GhostItems.hasSameItem(menu.getCarried());
        }
        if (blocked) ci.cancel();
    }

    @Inject(method = "handleCreativeModeItemAdd", at = @At("HEAD"), cancellable = true)
    private void fakeitem$creativeAdd(ItemStack stack, int slot, CallbackInfo ci) {
        if (GhostItems.isGhost(stack)) ci.cancel();
    }

    @Inject(method = "handleCreativeModeItemDrop", at = @At("HEAD"), cancellable = true)
    private void fakeitem$creativeDrop(ItemStack stack, CallbackInfo ci) {
        if (GhostItems.isGhost(stack)) ci.cancel();
    }
}
