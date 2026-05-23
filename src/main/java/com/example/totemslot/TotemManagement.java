package com.example.totemslot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class TotemSlotMod implements ClientModInitializer {
    // Change this if you meant a different inventory slot.
    private static final int TARGET_SLOT = 13;

    // Player inventory screen handler slots:
    // 9-35 = main inventory
    // 36-44 = hotbar
    // 45 = offhand
    private static final int MAIN_START = 9;
    private static final int MAIN_END = 35;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
    }

    private void onEndClientTick(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;

        // Only touch the player inventory screen handler, not chests, crafting tables, etc.
        if (client.currentScreenHandler != client.player.playerScreenHandler) return;

        if (!client.player.currentScreenHandler.getCursorStack().isEmpty()) return;

        ItemStack targetStack = client.player.currentScreenHandler.getSlot(TARGET_SLOT).getStack();
        if (isTotem(targetStack)) return;

        int sourceSlot = findTotemSlot(client);
        if (sourceSlot == -1) return;

        int syncId = client.player.currentScreenHandler.syncId;

        // Pick up totem from source, place it into target, then put the displaced item back.
        click(client, syncId, sourceSlot);
        click(client, syncId, TARGET_SLOT);
        click(client, syncId, sourceSlot);
    }

    private int findTotemSlot(MinecraftClient client) {
        for (int slot = MAIN_START; slot <= MAIN_END; slot++) {
            if (slot == TARGET_SLOT) continue;

            ItemStack stack = client.player.currentScreenHandler.getSlot(slot).getStack();
            if (isTotem(stack)) {
                return slot;
            }
        }
        return -1;
    }

    private boolean isTotem(ItemStack stack) {
        return !stack.isEmpty() && stack.isOf(Items.TOTEM_OF_UNDYING);
    }

    private void click(MinecraftClient client, int syncId, int slotId) {
        client.interactionManager.clickSlot(
                syncId,
                slotId,
                0,
                SlotActionType.PICKUP,
                client.player
        );
    }
}
