package com.realrleready2.login;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public record LoginAnchor(ServerLevel level, Vec3 position, float yRot, float xRot) {
    public static LoginAnchor capture(ServerPlayer player) {
        return new LoginAnchor(
                (ServerLevel) player.level(),
                player.position(),
                player.getYRot(),
                player.getXRot()
        );
    }
}
