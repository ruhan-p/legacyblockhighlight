package com.infloat.legacyblockhighlight.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class BlockHighlightConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static File getConfigFile() {
        return new File(FabricLoader.getInstance().getConfigDir().toFile(), "legacyblockhighlight.json");
    }

    // Global toggle
    public boolean enabled = true;

    // Outline
    public float outlineRed = 0.0f;
    public float outlineGreen = 0.0f;
    public float outlineBlue = 0.0f;
    public float outlineAlpha = 1.0f;
    public float outlineThickness = 2.0f;
    public boolean rainbowOutline = false;

    // Visibility
    public boolean xray = true;

    // Fill
    public boolean fillEnabled = true;
    public FillMode fillMode = FillMode.VOLUME;
    public float fillRed = 1.0f;
    public float fillGreen = 1.0f;
    public float fillBlue = 1.0f;
    public float fillAlpha = 0.3f;

    public enum FillMode {
        VOLUME, SURFACE
    }

    public static BlockHighlightConfig load() {
        File file = getConfigFile();
        if (!file.exists()) {
            BlockHighlightConfig config = new BlockHighlightConfig();
            config.save();
            return config;
        }
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            BlockHighlightConfig config = GSON.fromJson(reader, BlockHighlightConfig.class);
            return config != null ? config : new BlockHighlightConfig();
        } catch (Exception e) {
            return new BlockHighlightConfig();
        }
    }

    public void save() {
        File file = getConfigFile();
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            GSON.toJson(this, writer);
        } catch (Exception ignored) {
        }
    }
}
