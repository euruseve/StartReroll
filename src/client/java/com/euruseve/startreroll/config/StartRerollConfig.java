package com.euruseve.startreroll.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class StartRerollConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("startreroll.json");

    public enum RerollDelay {
        ALWAYS(0, "always"),
        ONE_MIN(60, "1 minute"),
        FIVE_MIN(300, "5 minutes"),
        THIRTY_MIN(1800, "30 minutes");

        public final int seconds;
        public final String label;

        RerollDelay(int seconds, String label) {
            this.seconds = seconds;
            this.label = label;
        }
    }

    private static class Data {
        RerollDelay delay = RerollDelay.ALWAYS;
    }

    private static Data data = new Data();

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (var reader = Files.newBufferedReader(CONFIG_PATH)) {
                Data loaded = GSON.fromJson(reader, Data.class);
                if (loaded != null) data = loaded;
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            save();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (var writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static RerollDelay getDelay() {
        return data.delay;
    }

    public static void setDelay(RerollDelay delay) {
        data.delay = delay;
        save();
    }
}