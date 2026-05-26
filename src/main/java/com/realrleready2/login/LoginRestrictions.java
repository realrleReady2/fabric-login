package com.realrleready2.login;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;

import java.util.Set;

public final class LoginRestrictions {
    private LoginRestrictions() {
    }

    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (player instanceof ServerPlayer serverPlayer && world.isClientSide()) {
                return true;
            }
            if (player instanceof ServerPlayer serverPlayer) {
                return allow(serverPlayer);
            }
            return true;
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (player instanceof ServerPlayer serverPlayer && !world.isClientSide()) {
                return allow(serverPlayer) ? InteractionResult.PASS : InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (player instanceof ServerPlayer serverPlayer && !world.isClientSide()) {
                return allow(serverPlayer) ? InteractionResult.PASS : InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (player instanceof ServerPlayer serverPlayer && !world.isClientSide()) {
                return allow(serverPlayer) ? InteractionResult.PASS : InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> allow(sender));
    }

    public static void tickMovementLock(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (LoginMod.AUTH.isLoggedIn(player)) {
                continue;
            }

            LoginAnchor anchor = LoginMod.AUTH.getAnchor(player);
            if (player.level() != anchor.level()) {
                teleportToAnchor(player, anchor);
                continue;
            }

            if (player.position().distanceToSqr(anchor.position()) > 0.01D) {
                teleportToAnchor(player, anchor);
                player.setDeltaMovement(0.0D, 0.0D, 0.0D);
            }
        }
    }

    private static void teleportToAnchor(ServerPlayer player, LoginAnchor anchor) {
        player.teleportTo(
                anchor.level(),
                anchor.position().x,
                anchor.position().y,
                anchor.position().z,
                Set.of(),
                anchor.yRot(),
                anchor.xRot(),
                false
        );
    }

    private static boolean allow(ServerPlayer player) {
        if (LoginMod.AUTH.isLoggedIn(player)) {
            return true;
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "You must /login or /register before playing."));
        return false;
    }
}
