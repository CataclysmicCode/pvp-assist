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
    public String spammerRawMessages = "Tpa for free lootdrop! I have 10 stacks of diamond blocks, over 200 skellies, 2 stacks of ancient debris, and one elytra. Be the first to find it and i'll give you a bonus set of netherite armor for free!|I'm quitting, giving away all three of my bases. I have a stash, a bone block crafter and a home set at dr donut's pearl. First to tpa get's to choose whichever one they want! I'm only tping one person so hurry!|I'm at 0, 0, 0 and it's crazy. There are like 20 people here fighting, if you're good at pvp tp and help me out, i'm about to die! I've already got 3 sets of max armor i can give one away if anyone is open to help.|Boy i can't stand this server. I lost over 4b in orders cuz of a glitch. i selected elytra but it didn't register and rendered a ghost item. before i knew it i had ordered 20 stone for 200m each. I burned the stone. The end.|Pay me up to 150m and i'll double it instantly! Not doing anything under 10m. Tpa to make a deal. If you don't think i can do it, /bal me. Limited time only! Also bring leather boots. Idk why just do it. It's funny.|I swear if one more person escapes my trap then i'm gonna have to do something drastic... like tp my alt account into the trap over and over just to make myself feel better. Really i'm having a crisis here. Tpa to help a worthy cause.|Tpa for 1v1 hole fight. Also cactus. I like cactus. They are soft. And cuddly. -_- just tpa it's obvious i'm trying to trap you, idk why i bother making it convincing noone reads this stuff anyways, all us trappers know that.|Tpa if you like cheese, or noodles, or tomatos, or beef, or garlic, or bread crumbs, or... wait isn't that oddly like spaghetti? Or perhaps it's pizza... all food seems to taste the same once you've chewed it enough in my opinion.";

    public boolean tpahereEnabled = false;
    public int tpahereDelaySeconds = 10;
    public int tpahereScanDelayMs = 200;
    public String tpahereCurrentPrefix = "aaa";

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