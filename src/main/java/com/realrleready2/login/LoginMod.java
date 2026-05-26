package com.realrleready2.login;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginMod implements ModInitializer {
    public static final String MOD_ID = "fabric_login";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static AuthManager AUTH;

    @Override
    public void onInitialize() {
        AUTH = new AuthManager(new AccountStore());
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                LoginCommands.register(dispatcher));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                AUTH.onJoin(handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                AUTH.onDisconnect(handler.getPlayer()));
        LoginRestrictions.register();
        ServerTickEvents.END_SERVER_TICK.register(LoginRestrictions::tickMovementLock);
        LOGGER.info("Fabric Login loaded. Use /register and /login on offline-mode servers.");
    }
}
