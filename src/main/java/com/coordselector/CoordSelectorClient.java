package com.coordselector;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;

public class CoordSelectorClient implements ClientModInitializer {

    private static long lastPos1Time = 0;

    @Override
    public void onInitializeClient() {
        CoordSelectorConfig.HANDLER.load();

        // Register .csclear command
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("csclear")
                .executes(ctx -> {
                    SelectionState.pos1 = null;
                    SelectionState.pos2 = null;
                    ctx.getSource().sendFeedback(Component.literal("§7Selection cleared."));
                    return 1;
                })
            );
        });

        // Left-click with paper to set pos1
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (!world.isClientSide()) return InteractionResult.PASS;
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (player.getItemInHand(hand).getItem() != Items.PAPER) return InteractionResult.PASS;

            long now = System.currentTimeMillis();
            if (now - lastPos1Time < 100) return InteractionResult.SUCCESS;
            lastPos1Time = now;

            SelectionState.pos1 = pos;
            SelectionState.pos2 = null;
            sendMessage(player, "§aPosition 1 set: §f" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ());
            return InteractionResult.SUCCESS;
        });

        // Right-click with paper to set pos2
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide()) return InteractionResult.PASS;
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (player.getItemInHand(hand).getItem() != Items.PAPER) return InteractionResult.PASS;
            if (SelectionState.pos1 == null) {
                sendMessage(player, "§cSet position 1 first (left-click a block).");
                return InteractionResult.SUCCESS;
            }

            BlockPos clicked = hitResult.getBlockPos();
            SelectionState.pos2 = clicked;
            long vol = SelectionState.calcVolume();
            BlockPos p1 = SelectionState.pos1;
            sendMessage(player,
                "§bpos1: §f" + p1.getX() + ", " + p1.getY() + ", " + p1.getZ() +
                "  §bpos2: §f" + clicked.getX() + ", " + clicked.getY() + ", " + clicked.getZ() +
                "  §btotal blocks: §f" + vol);
            return InteractionResult.SUCCESS;
        });
    }

    private void sendMessage(net.minecraft.world.entity.player.Player player, String msg) {
        player.displayClientMessage(Component.literal(msg), false);
    }
}
