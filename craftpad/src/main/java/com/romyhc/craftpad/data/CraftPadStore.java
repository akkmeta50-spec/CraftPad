package com.romyhc.craftpad.data;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Client-local preferences and demo wallet. */
public final class CraftPadStore {
    private static final Properties DATA = new Properties();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("craftpad.properties");
    private static boolean loaded;

    private CraftPadStore() {}

    private static synchronized void load() {
        if (loaded) return;
        loaded = true;
        try {
            if (Files.exists(FILE)) {
                try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) { DATA.load(reader); }
            }
        } catch (IOException ignored) { }
    }

    private static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                DATA.store(writer, "CraftPad local preferences");
            }
        } catch (IOException ignored) { }
    }

    public static synchronized int getBalance() {
        load();
        try { return Math.max(0, Integer.parseInt(DATA.getProperty("wallet", "2500"))); }
        catch (NumberFormatException ignored) { return 2500; }
    }

    public static synchronized void changeBalance(int delta) {
        load();
        DATA.setProperty("wallet", Integer.toString(Math.max(0, getBalance() + delta)));
        save();
    }

    public static synchronized String getNote() {
        load();
        return DATA.getProperty("note", "Добро пожаловать в CraftPad.\n\nТвои заметки сохраняются локально.");
    }

    public static synchronized void setNote(String note) {
        load();
        DATA.setProperty("note", note == null ? "" : note.substring(0, Math.min(1200, note.length())));
        save();
    }

    public static synchronized boolean isTwentyFourHour() {
        load();
        return Boolean.parseBoolean(DATA.getProperty("clock_24h", "true"));
    }

    public static synchronized void toggleClockFormat() {
        load();
        DATA.setProperty("clock_24h", Boolean.toString(!isTwentyFourHour()));
        save();
    }

    public static synchronized String getTheme() {
        load();
        return DATA.getProperty("theme", "violet");
    }

    public static synchronized void setTheme(String theme) {
        load();
        DATA.setProperty("theme", theme);
        save();
    }
}
