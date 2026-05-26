package com.realrleready2.login;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AuthManager {
    private static final int BCRYPT_ROUNDS = 12;
    private static final long LOGIN_COOLDOWN_MS = 3_000L;
    private static final int MAX_ATTEMPTS = 5;

    private final AccountStore store;
    private final Set<UUID> loggedIn = ConcurrentHashMap.newKeySet();
    private final Map<UUID, LoginAnchor> anchors = new ConcurrentHashMap<>();
    private final Map<String, AttemptState> attempts = new ConcurrentHashMap<>();

    public AuthManager(AccountStore store) {
        this.store = store;
    }

    public void onJoin(ServerPlayer player) {
        anchors.put(player.getUUID(), LoginAnchor.capture(player));
        if (!isLoggedIn(player)) {
            player.sendSystemMessage(Component.literal(
                    "You are not logged in. Use /register <password> <confirm> or /login <password>."));
        }
    }

    public void onDisconnect(ServerPlayer player) {
        loggedIn.remove(player.getUUID());
        anchors.remove(player.getUUID());
        attempts.remove(player.getGameProfile().name().toLowerCase(Locale.ROOT));
    }

    public boolean isLoggedIn(ServerPlayer player) {
        return loggedIn.contains(player.getUUID());
    }

    public LoginAnchor getAnchor(ServerPlayer player) {
        return anchors.computeIfAbsent(player.getUUID(), ignored -> LoginAnchor.capture(player));
    }

    public boolean register(ServerPlayer player, String password, String confirm) {
        if (isLoggedIn(player)) {
            return fail(player, "You are already logged in.");
        }
        if (!password.equals(confirm)) {
            return fail(player, "Passwords do not match.");
        }
        if (password.length() < 4) {
            return fail(player, "Password must be at least 4 characters.");
        }

        String name = normalize(player);
        if (store.hasAccount(name)) {
            return fail(player, "That username is already registered. Use /login.");
        }

        store.put(name, BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_ROUNDS)));
        loggedIn.add(player.getUUID());
        player.sendSystemMessage(Component.literal("Account registered. You are now logged in."));
        return true;
    }

    public boolean login(ServerPlayer player, String password) {
        if (isLoggedIn(player)) {
            return fail(player, "You are already logged in.");
        }

        String name = normalize(player);
        if (!checkAttemptAllowed(name, player)) {
            return false;
        }

        String hash = store.get(name);
        if (hash == null) {
            recordFailedAttempt(name);
            return fail(player, "No account found. Use /register <password> <confirm>.");
        }

        if (!BCrypt.checkpw(password, hash)) {
            recordFailedAttempt(name);
            return fail(player, "Incorrect password.");
        }

        clearAttempts(name);
        loggedIn.add(player.getUUID());
        player.sendSystemMessage(Component.literal("Logged in successfully."));
        return true;
    }

    public boolean logout(ServerPlayer player) {
        if (!loggedIn.remove(player.getUUID())) {
            return fail(player, "You are not logged in.");
        }
        anchors.put(player.getUUID(), LoginAnchor.capture(player));
        player.sendSystemMessage(Component.literal("Logged out. Use /login to play again."));
        return true;
    }

    private boolean checkAttemptAllowed(String name, ServerPlayer player) {
        AttemptState state = attempts.get(name);
        if (state == null) {
            return true;
        }
        long now = System.currentTimeMillis();
        if (now < state.blockedUntilMs) {
            long seconds = (state.blockedUntilMs - now + 999) / 1000;
            player.sendSystemMessage(Component.literal(
                    "Too many failed attempts. Try again in " + seconds + "s."));
            return false;
        }
        if (now - state.lastAttemptMs < LOGIN_COOLDOWN_MS) {
            player.sendSystemMessage(Component.literal("Please wait before trying again."));
            return false;
        }
        return true;
    }

    private void recordFailedAttempt(String name) {
        AttemptState state = attempts.computeIfAbsent(name, ignored -> new AttemptState());
        state.failures++;
        state.lastAttemptMs = System.currentTimeMillis();
        if (state.failures >= MAX_ATTEMPTS) {
            state.blockedUntilMs = state.lastAttemptMs + 60_000L;
            state.failures = 0;
        }
    }

    private void clearAttempts(String name) {
        attempts.remove(name);
    }

    private static String normalize(ServerPlayer player) {
        return player.getGameProfile().name().toLowerCase(Locale.ROOT);
    }

    private static boolean fail(ServerPlayer player, String message) {
        player.sendSystemMessage(Component.literal(message));
        return false;
    }

    private static final class AttemptState {
        private int failures;
        private long lastAttemptMs;
        private long blockedUntilMs;
    }
}
