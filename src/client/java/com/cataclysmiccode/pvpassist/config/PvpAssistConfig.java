package com.cataclysmiccode.pvpassist.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class PvpAssistConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "pvpassist.json");

    // Autototem
    public boolean autoTotemEnabled = false;
    public int safetySlot = 6;
    public int reactionMin = 50;
    public int reactionMax = 100;
    public int inventoryMin = 20;
    public int inventoryMax = 40;
    public int hoverMin = 50;
    public int hoverMax = 100;
    public int swapMin = 50;
    public int swapMax = 100;
    public int restockMin = 20;
    public int restockMax = 40;
    public int restoreMin = 20;
    public int restoreMax = 40;

    // Anchors
    public int anchorSlot = 1; 
    public int glowstoneSlot = 3;
    public int anchorSwapDelay = 30;
    public int anchorPlaceDelay = 60;
    public int glowstoneSwapDelay = 30;
    public int glowstoneChargeDelay = 60;
    public int explodeSwapDelay = 30;
    public int explodeDelay = 60;

    public boolean clickDelayEnabled = true;
    public int clickDelayDurationMs = 1000;
    public int clickDelayRadius = 15;

    public boolean spammerEnabled = false;
    public int spammerDelaySeconds = 10;
    public String spammerRawMessages = "Tpa for free lootdrop!|I'm quitting, tpa for stash givaway!|Pay me up to 150m and i'll double it!";

    public static PvpAssistConfig INSTANCE = new PvpAssistConfig();

    public static void load() {
        if (FILE.exists()) {
            try (FileReader reader = new FileReader(FILE)) {
                INSTANCE = GSON.fromJson(reader, PvpAssistConfig.class);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            save(); // Create default config
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(FILE)) {
            GSON.toJson(INSTANCE, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}