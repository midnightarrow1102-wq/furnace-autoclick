package com.custom.furnaceautoclick;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.AbstractFurnaceScreenHandler;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.screen.SmokerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public class FurnaceAutoManager {
    private static final int SLOT_INPUT = 0;
    private static final int SLOT_FUEL = 1;
    private static final int SLOT_OUTPUT = 2;
    private static final int INV_START = 3;
    private static final int INV_END = 38;

    private int lastHandledSyncId = -1;

    public void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        ClientPlayerInteractionManager interaction = client.interactionManager;
        if (player == null || interaction == null) {
            lastHandledSyncId = -1;
            return;
        }

        if (!(player.currentScreenHandler instanceof FurnaceScreenHandler
                || player.currentScreenHandler instanceof SmokerScreenHandler)) {
            lastHandledSyncId = -1;
            return;
        }

        ModConfig cfg = ModConfig.get();
        if (!cfg.furnaceEnabled) {
            return;
        }

        AbstractFurnaceScreenHandler handler = (AbstractFurnaceScreenHandler) player.currentScreenHandler;
        int syncId = handler.syncId;

        if (cfg.furnaceMode == ModConfig.FurnaceMode.EXTRACT_OUTPUT) {
            extractOutput(handler, interaction, player, cfg.extractOutput);
            lastHandledSyncId = syncId;
            return;
        }

        if (lastHandledSyncId == syncId) {
            return;
        }
        lastHandledSyncId = syncId;

        if (cfg.furnaceMode == ModConfig.FurnaceMode.LOAD_FUEL) {
            fillFurnaceSlot(handler, interaction, player, SLOT_FUEL, Items.COAL_BLOCK);
        } else if (cfg.furnaceMode == ModConfig.FurnaceMode.LOAD_INPUT) {
            fillFurnaceSlot(handler, interaction, player, SLOT_INPUT, cfg.smeltInput.item);
        }
    }

    private void fillFurnaceSlot(
            AbstractFurnaceScreenHandler handler,
            ClientPlayerInteractionManager interaction,
            ClientPlayerEntity player,
            int targetSlot,
            Item targetItem
    ) {
        ItemStack current = handler.getSlot(targetSlot).getStack();

        if (!current.isEmpty() && current.getItem() != targetItem) {
            return;
        }

        int maxStack = targetItem.getMaxCount();
        int syncId = handler.syncId;

        while (handler.getSlot(targetSlot).getStack().getCount() < maxStack) {
            int sourceSlot = findBestInventorySlot(handler, targetItem);
            if (sourceSlot == -1) {
                break;
            }

            interaction.clickSlot(syncId, sourceSlot, 0, SlotActionType.PICKUP, player);
            interaction.clickSlot(syncId, targetSlot, 0, SlotActionType.PICKUP, player);

            if (!handler.getCursorStack().isEmpty()) {
                interaction.clickSlot(syncId, sourceSlot, 0, SlotActionType.PICKUP, player);
                break;
            }
        }
    }

    private int findBestInventorySlot(AbstractFurnaceScreenHandler handler, Item targetItem) {
        int bestSlot = -1;
        int bestCount = 0;

        int maxIndex = Math.min(INV_END, handler.slots.size() - 1);
        for (int i = INV_START; i <= maxIndex; i++) {
            ItemStack stack = handler.getSlot(i).getStack();
            if (!stack.isEmpty() && stack.getItem() == targetItem) {
                if (stack.getCount() > bestCount) {
                    bestCount = stack.getCount();
                    bestSlot = i;
                    if (bestCount >= targetItem.getMaxCount()) {
                        return bestSlot;
                    }
                }
            }
        }
        return bestSlot;
    }

    private void extractOutput(
            AbstractFurnaceScreenHandler handler,
            ClientPlayerInteractionManager interaction,
            ClientPlayerEntity player,
            ModConfig.ExtractOutput filter
    ) {
        ItemStack outStack = handler.getSlot(SLOT_OUTPUT).getStack();
        if (!outStack.isEmpty() && filter.matches(outStack.getItem())) {
            interaction.clickSlot(handler.syncId, SLOT_OUTPUT, 0, SlotActionType.QUICK_MOVE, player);
        }
    }
}
