package com.realrleready2.login;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class AccountStore {
    private static final Logger LOGGER = LoggerFactory.getLogger(AccountStore.class);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {}.getType();

    private final Path file;
    private final Map<String, String> accounts = new HashMap<>();

    public AccountStore() {
        Path configDir = FabricLoader.getInstance().getConfigDir().resolve("fabric_login");
        this.file = configDir.resolve("accounts.json");
        load();
    }

    public boolean hasAccount(String username) {
        return accounts.containsKey(username);
    }

    public String get(String username) {
        return accounts.get(username);
    }

    public void put(String username, String bcryptHash) {
        accounts.put(username, bcryptHash);
        save();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(file)) {
            Map<String, String> loaded = GSON.fromJson(reader, MAP_TYPE);
            if (loaded != null) {
                accounts.clear();
                accounts.putAll(loaded);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to load accounts from {}", file, e);
        }
    }

    private void save() {
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(accounts, MAP_TYPE, writer);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to save accounts to {}", file, e);
        }
    }
}
