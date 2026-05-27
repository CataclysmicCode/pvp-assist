package com.cataclysmiccode.pvpassist.config;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;

public class ConfigScreenBuilder {

    public static Screen createScreen(Screen parent) {
        return YetAnotherConfigLib.createBuilder()
            .title(Text.literal("Pvp Assist Configuration"))
            
            // We use one main category to hold all module groups
            .category(ConfigCategory.createBuilder()
                .name(Text.literal("Modules"))
                .tooltip(Text.literal("Configure pvp assist settings."))
                
                // --- Auto Totem ---
                .group(OptionGroup.createBuilder()
                    .name(Text.literal("Auto Totem"))
                    .description(OptionDescription.of(Text.literal("Advanced ghost retotemer for HT2 PvP.")))

                    // --- Main Toggles ---
                    .option(Option.<Boolean>createBuilder()
                        .name(Text.literal("Enabled"))
                        .description(OptionDescription.of(Text.literal("Enable or disable the retotemer module.")))
                        .binding(true, 
                            () -> PvpAssistConfig.INSTANCE.autoTotemEnabled, 
                            val -> PvpAssistConfig.INSTANCE.autoTotemEnabled = val)
                        .controller(BooleanControllerBuilder::create)
                        .build())

                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Safety Slot Index"))
                        .description(OptionDescription.of(Text.literal("The hotbar slot used for emergency totems (0-8).")))
                        .binding(6, 
                            () -> PvpAssistConfig.INSTANCE.safetySlot, 
                            val -> PvpAssistConfig.INSTANCE.safetySlot = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 8).step(1))
                        .build())

                    // --- 1. Reaction Delay (Pop -> Hotbar Swap) ---
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Reaction Min (ms)"))
                        .binding(50, () -> PvpAssistConfig.INSTANCE.reactionMin, val -> PvpAssistConfig.INSTANCE.reactionMin = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 500).step(5))
                        .build())
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Reaction Max (ms)"))
                        .binding(100, () -> PvpAssistConfig.INSTANCE.reactionMax, val -> PvpAssistConfig.INSTANCE.reactionMax = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 500).step(5))
                        .build())

                    // --- 2. Inventory Delay (Swap -> Open GUI) ---
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Inventory Min (ms)"))
                        .binding(20, () -> PvpAssistConfig.INSTANCE.inventoryMin, val -> PvpAssistConfig.INSTANCE.inventoryMin = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 500).step(5))
                        .build())
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Inventory Max (ms)"))
                        .binding(40, () -> PvpAssistConfig.INSTANCE.inventoryMax, val -> PvpAssistConfig.INSTANCE.inventoryMax = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 500).step(5))
                        .build())

                    // --- 3. Hover Delay (Open -> Mouse Move) ---
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Hover Min (ms)"))
                        .binding(50, () -> PvpAssistConfig.INSTANCE.hoverMin, val -> PvpAssistConfig.INSTANCE.hoverMin = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 500).step(5))
                        .build())
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Hover Max (ms)"))
                        .binding(100, () -> PvpAssistConfig.INSTANCE.hoverMax, val -> PvpAssistConfig.INSTANCE.hoverMax = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 500).step(5))
                        .build())

                    // --- 4. Swap Delay (Move -> Keybind Swap) ---
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Swap Min (ms)"))
                        .binding(50, () -> PvpAssistConfig.INSTANCE.swapMin, val -> PvpAssistConfig.INSTANCE.swapMin = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 500).step(5))
                        .build())
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Swap Max (ms)"))
                        .binding(100, () -> PvpAssistConfig.INSTANCE.swapMax, val -> PvpAssistConfig.INSTANCE.swapMax = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 500).step(5))
                        .build())

                    // --- 5. Restock Delay (Swap -> Close/Next Item) ---
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Restock Min (ms)"))
                        .binding(20, () -> PvpAssistConfig.INSTANCE.restockMin, val -> PvpAssistConfig.INSTANCE.restockMin = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 500).step(5))
                        .build())
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Restock Max (ms)"))
                        .binding(40, () -> PvpAssistConfig.INSTANCE.restockMax, val -> PvpAssistConfig.INSTANCE.restockMax = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 500).step(5))
                        .build())

                    // --- 6. Restore Delay (Close -> Original Slot) ---
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Restore Min (ms)"))
                        .binding(20, () -> PvpAssistConfig.INSTANCE.restoreMin, val -> PvpAssistConfig.INSTANCE.restoreMin = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 500).step(5))
                        .build())
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Restore Max (ms)"))
                        .binding(40, () -> PvpAssistConfig.INSTANCE.restoreMax, val -> PvpAssistConfig.INSTANCE.restoreMax = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 500).step(5))
                        .build())
                    .collapsed(true)
                    .build())
                
                // --- Fast Anchor ---
                /*
                .group(OptionGroup.createBuilder()
                    .name(Text.literal("Fast Anchor"))
                    .description(OptionDescription.of(Text.literal("Automated anchor placement and detonation.")))

                    // --- Slot Configuration ---
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Anchor Slot Index"))
                        .description(OptionDescription.of(Text.literal("Hotbar slot for Respawn Anchors (0-8).")))
                        .binding(1, 
                            () -> PvpAssistConfig.INSTANCE.anchorSlot, 
                            val -> PvpAssistConfig.INSTANCE.anchorSlot = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 8).step(1))
                        .build())

                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Glowstone Slot Index"))
                        .description(OptionDescription.of(Text.literal("Hotbar slot for Glowstone (0-8).")))
                        .binding(3, 
                            () -> PvpAssistConfig.INSTANCE.glowstoneSlot, 
                            val -> PvpAssistConfig.INSTANCE.glowstoneSlot = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 8).step(1))
                        .build())

                    // --- Delay Configuration ---
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Anchor Swap Delay (ms)"))
                        .binding(30, 
                            () -> PvpAssistConfig.INSTANCE.anchorSwapDelay, 
                            val -> PvpAssistConfig.INSTANCE.anchorSwapDelay = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 200).step(5))
                        .build())

                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Placement Delay (ms)"))
                        .binding(60, 
                            () -> PvpAssistConfig.INSTANCE.anchorPlaceDelay, 
                            val -> PvpAssistConfig.INSTANCE.anchorPlaceDelay = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 200).step(5))
                        .build())

                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Glowstone Swap Delay (ms)"))
                        .binding(30, 
                            () -> PvpAssistConfig.INSTANCE.glowstoneSwapDelay, 
                            val -> PvpAssistConfig.INSTANCE.glowstoneSwapDelay = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 200).step(5))
                        .build())

                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Charge Delay (ms)"))
                        .binding(60, 
                            () -> PvpAssistConfig.INSTANCE.glowstoneChargeDelay, 
                            val -> PvpAssistConfig.INSTANCE.glowstoneChargeDelay = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 200).step(5))
                        .build())

                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Safety Swap Delay (ms)"))
                        .description(OptionDescription.of(Text.literal("Delay before swapping to totem for safety.")))
                        .binding(30, 
                            () -> PvpAssistConfig.INSTANCE.explodeSwapDelay, 
                            val -> PvpAssistConfig.INSTANCE.explodeSwapDelay = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 200).step(5))
                        .build())

                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Explosion Delay (ms)"))
                        .binding(60, 
                            () -> PvpAssistConfig.INSTANCE.explodeDelay, 
                            val -> PvpAssistConfig.INSTANCE.explodeDelay = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 200).step(5))
                        .build())
                    
                    .collapsed(true)
                    .build())
                */
                
                // --- Anti-Click ---
                .group(OptionGroup.createBuilder()
                    .name(Text.literal("Anti-Click"))
                    .description(OptionDescription.of(Text.literal("Prevents accidental clicks right after an enemy dies.")))
                    .collapsed(true)

                    // --- Enable Toggle ---
                    .option(Option.<Boolean>createBuilder()
                        .name(Text.literal("Enabled"))
                        .binding(false, 
                            () -> PvpAssistConfig.INSTANCE.clickDelayEnabled, 
                            val -> PvpAssistConfig.INSTANCE.clickDelayEnabled = val)
                        .controller(BooleanControllerBuilder::create)
                        .build())

                    // --- Duration Delay ---
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Lockout Duration (ms)"))
                        .description(OptionDescription.of(Text.literal("How long to block mouse clicks after a kill.")))
                        .binding(1000, 
                            () -> PvpAssistConfig.INSTANCE.clickDelayDurationMs, 
                            val -> PvpAssistConfig.INSTANCE.clickDelayDurationMs = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 3000).step(50))
                        .build())

                    // --- Radius Check ---
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Detection Radius (Blocks)"))
                        .description(OptionDescription.of(Text.literal("Only trigger if the player dies within this distance.")))
                        .binding(15, 
                            () -> PvpAssistConfig.INSTANCE.clickDelayRadius, 
                            val -> PvpAssistConfig.INSTANCE.clickDelayRadius = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(1, 50).step(1))
                        .build())
                    
                    .collapsed(true)
                    .build())
                
                // --- Chat Spammer ---
                .group(OptionGroup.createBuilder()
                    .name(Text.literal("Attention Attractor"))
                    .description(OptionDescription.of(Text.literal("Cycles through custom chat statements at an interval.")))
                    .collapsed(true) // Starts folded/closed by default

                    .option(Option.<Boolean>createBuilder()
                        .name(Text.literal("Enabled"))
                        .binding(false, 
                            () -> PvpAssistConfig.INSTANCE.spammerEnabled, 
                            val -> PvpAssistConfig.INSTANCE.spammerEnabled = val)
                        .controller(BooleanControllerBuilder::create)
                        .build())

                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Broadcast Interval (Seconds)"))
                        .description(OptionDescription.of(Text.literal("How long to wait between sending each message.")))
                        .binding(10, 
                            () -> PvpAssistConfig.INSTANCE.spammerDelaySeconds, 
                            val -> PvpAssistConfig.INSTANCE.spammerDelaySeconds = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(1, 60).step(1))
                        .build())

                    .option(Option.<String>createBuilder()
                        .name(Text.literal("Messages (Split with | )"))
                        .description(OptionDescription.of(Text.literal("Type your phrases separated by a '|'. Example: Hello|Goodbye|GG")))
                        .binding("Message 1|Message 2", 
                            () -> PvpAssistConfig.INSTANCE.spammerRawMessages, 
                            val -> PvpAssistConfig.INSTANCE.spammerRawMessages = val)
                        .controller(StringControllerBuilder::create)
                        .build())

                    .build())
                
                // --- TpaHere Cycle ---
                /*
                .group(OptionGroup.createBuilder()
                    .name(Text.literal("TpaHere Cycle"))
                    .description(OptionDescription.of(Text.literal("Automatically /tpahere's everyone on the server alphabetically.")))
                    .collapsed(true)

                    // --- Master Enable Toggle ---
                    .option(Option.<Boolean>createBuilder()
                        .name(Text.literal("Enabled"))
                        .binding(false, 
                            () -> PvpAssistConfig.INSTANCE.tpahereEnabled, 
                            val -> PvpAssistConfig.INSTANCE.tpahereEnabled = val)
                        .controller(BooleanControllerBuilder::create)
                        .build())

                    // --- Command Interval Slider (The Slow TPA Delay) ---
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("TpaHere Delay (Seconds)"))
                        .binding(10, 
                            () -> PvpAssistConfig.INSTANCE.tpahereDelaySeconds, 
                            val -> PvpAssistConfig.INSTANCE.tpahereDelaySeconds = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(1, 60).step(1))
                        .build())

                    // --- Packet Scan Delay Slider (The Fast Search Delay) ---
                    .option(Option.<Integer>createBuilder()
                        .name(Text.literal("Scan Speed Throttle (ms)"))
                        .description(OptionDescription.of(Text.literal("How long to wait between scanning empty prefixes. Lower = Faster, Higher = Safer.")))
                        .binding(200, 
                            () -> PvpAssistConfig.INSTANCE.tpahereScanDelayMs, 
                            val -> PvpAssistConfig.INSTANCE.tpahereScanDelayMs = val)
                        .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(50, 1000).step(25))
                        .build())

                    // --- Live Progress Search Prefix Input Field ---
                    .option(Option.<String>createBuilder()
                        .name(Text.literal("Current Alphabet Index Prefix"))
                        .description(OptionDescription.of(Text.literal("The string the scraper engine is on. Type 'aaa' to reset back to the start!")))
                        .binding("aaa", 
                            () -> PvpAssistConfig.INSTANCE.tpahereCurrentPrefix, 
                            val -> PvpAssistConfig.INSTANCE.tpahereCurrentPrefix = val.toLowerCase().replaceAll("[^a-z]", ""))
                        .controller(StringControllerBuilder::create)
                        .build())

                    .build())
                */
               
            .build())
            .save(PvpAssistConfig::save)
            .build()
            .generateScreen(parent);
    }
}