package com.custom.furnaceautoclick;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

public class AutoClickManager {

    public void tick(MinecraftClient client) {
        ModConfig cfg = ModConfig.get();
        if (!cfg.autoClickEnabled) {
            return;
        }

        ClientPlayerEntity player = client.player;
        ClientPlayerInteractionManager interaction = client.interactionManager;
        if (player == null || client.world == null || interaction == null) {
            return;
        }

        if (client.isPaused()) {
            return;
        }

        if (player.getAttackCooldownProgress(0.0f) < 1.0f) {
            return;
        }

        performLeftClickAttack(client, player, interaction);
    }

    private void performLeftClickAttack(
            MinecraftClient client,
            ClientPlayerEntity player,
            ClientPlayerInteractionManager interaction
    ) {
        HitResult target = client.crosshairTarget;

        if (target == null || target.getType() == HitResult.Type.MISS) {
            player.resetTicksSinceLastAttack();
            player.swingHand(Hand.MAIN_HAND);
            return;
        }

        if (target.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) target;
            interaction.attackEntity(player, entityHit.getEntity());
            player.swingHand(Hand.MAIN_HAND);
            return;
        }

        if (target.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) target;
            BlockPos pos = blockHit.getBlockPos();
            if (!client.world.getBlockState(pos).isAir()) {
                interaction.attackBlock(pos, blockHit.getSide());
            }
            player.resetTicksSinceLastAttack();
            player.swingHand(Hand.MAIN_HAND);
        }
    }
}
