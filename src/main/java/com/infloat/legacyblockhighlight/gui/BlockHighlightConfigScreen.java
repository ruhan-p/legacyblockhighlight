package com.infloat.legacyblockhighlight.gui;

import com.infloat.legacyblockhighlight.LegacyBlockHighlightMod;
import com.infloat.legacyblockhighlight.config.BlockHighlightConfig;
import com.infloat.legacyblockhighlight.config.BlockHighlightConfig.FillMode;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;

import java.util.ArrayList;
import java.util.List;

public class BlockHighlightConfigScreen extends Screen {

    private static final int LABEL_COLOR = 0xFFFFFF;
    private static final int RED_COLOR = 0xFF0000;
    private static final int GREEN_COLOR = 0x00FF00;
    private static final int BLUE_COLOR = 0x0000FF;


    private final Screen parent;

    // Outline fields
    private TextFieldWidget outlineR, outlineG, outlineB, outlineA;
    private TextFieldWidget outlineThickness;

    // Fill fields
    private TextFieldWidget fillR, fillG, fillB, fillA;
    private ButtonWidget fillToggleBtn;
    private ButtonWidget fillModeBtn;
    private ButtonWidget otbBtn;
    private ButtonWidget enabledBtn;
    private ButtonWidget rainbowBtn;

    private final List<TextFieldWidget> textFields = new ArrayList<>();
    private int nextFieldId = 100;

    // Button IDs
    private static final int BTN_FILL_TOGGLE = 0;
    private static final int BTN_FILL_MODE   = 1;
    private static final int BTN_DONE        = 2;
    private static final int BTN_OTB         = 3;
    private static final int BTN_ENABLED     = 4;
    private static final int BTN_RAINBOW     = 5;

    public BlockHighlightConfigScreen(Screen parent) {
        this.parent = parent;
    }

    @Override
    public void init() {
        textFields.clear();
        buttons.clear();

        BlockHighlightConfig cfg = LegacyBlockHighlightMod.CONFIG;
        int cx = this.width / 2;

        int ox = cx - 155;
        int oy = 60;

        // R G B A
        outlineR = addField(ox,       oy, 30, toInt(cfg.outlineRed));
        outlineG = addField(ox + 36,  oy, 30, toInt(cfg.outlineGreen));
        outlineB = addField(ox + 72,  oy, 30, toInt(cfg.outlineBlue));
        outlineA = addField(ox + 108, oy, 30, toPercent(cfg.outlineAlpha));

        outlineThickness = addField(ox + 60, 88, 60, cfg.outlineThickness);

        int fx = cx + 5;
        int fy = 60;

        fillR = addField(fx,       fy, 30, toInt(cfg.fillRed));
        fillG = addField(fx + 36,  fy, 30, toInt(cfg.fillGreen));
        fillB = addField(fx + 72,  fy, 30, toInt(cfg.fillBlue));
        fillA = addField(fx + 108, fy, 30, toPercent(cfg.fillAlpha));

        fillToggleBtn = new ButtonWidget(BTN_FILL_TOGGLE, fx, fy + 28, 75, 20,
                "Fill: " + (cfg.fillEnabled ? "ON" : "OFF"));
        buttons.add(fillToggleBtn);

        fillModeBtn = new ButtonWidget(BTN_FILL_MODE, fx + 80, fy + 28, 75, 20,
                "Mode: " + cfg.fillMode.name());
        buttons.add(fillModeBtn);

        otbBtn = new ButtonWidget(BTN_OTB, fx, fy + 54, 155, 20,
                "Outline Through Blocks: " + (cfg.otb ? "ON" : "OFF"));
        buttons.add(otbBtn);

        rainbowBtn = new ButtonWidget(BTN_RAINBOW, ox, oy + 54, 155, 20,
                "Chromatic: " + (cfg.rainbowOutline ? "ON" : "OFF"));
        buttons.add(rainbowBtn);

        enabledBtn = new ButtonWidget(BTN_ENABLED, cx - 77, this.height - 52, 154, 20,
                "Mod: " + (cfg.enabled ? "ENABLED" : "DISABLED"));
        buttons.add(enabledBtn);

        buttons.add(new ButtonWidget(BTN_DONE, cx - 50, this.height - 28, 100, 20, "Done"));
    }

    private TextFieldWidget addField(int x, int y, int width, int intValue) {
        return addField(x, y, width, String.valueOf(intValue));
    }

    private TextFieldWidget addField(int x, int y, int width, float floatValue) {
        return addField(x, y, width, String.format("%.2f", floatValue));
    }

    private TextFieldWidget addField(int x, int y, int width, String text) {
        TextFieldWidget field = new TextFieldWidget(nextFieldId++, this.textRenderer, x, y, width, 18);
        field.setMaxLength(6);
        field.setText(text);
        textFields.add(field);
        return field;
    }

    @Override
    protected void buttonClicked(ButtonWidget button) {
        BlockHighlightConfig cfg = LegacyBlockHighlightMod.CONFIG;
        switch (button.id) {
            case BTN_FILL_TOGGLE:
                cfg.fillEnabled = !cfg.fillEnabled;
                fillToggleBtn.message = "Fill: " + (cfg.fillEnabled ? "ON" : "OFF");
                break;
            case BTN_FILL_MODE:
                cfg.fillMode = (cfg.fillMode == FillMode.VOLUME) ? FillMode.FACE : FillMode.VOLUME;
                fillModeBtn.message = "Mode: " + cfg.fillMode.name();
                break;
            case BTN_OTB:
                cfg.otb = !cfg.otb;
                otbBtn.message = "Outline Through Blocks: " + (cfg.otb ? "ON" : "OFF");
                break;
            case BTN_RAINBOW:
                cfg.rainbowOutline = !cfg.rainbowOutline;
                rainbowBtn.message = "Chromatic: " + (cfg.rainbowOutline ? "ON" : "OFF");
                break;
            case BTN_ENABLED:
                cfg.enabled = !cfg.enabled;
                enabledBtn.message = "Mod: " + (cfg.enabled ? "ENABLED" : "DISABLED");
                break;
            case BTN_DONE:
                applyAndSave();
                this.client.setScreen(parent);
                break;
        }
    }

    @Override
    public void keyPressed(char chr, int keyCode) {
        for (TextFieldWidget field : textFields) {
            field.keyPressed(chr, keyCode);
        }
        super.keyPressed(chr, keyCode);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) {
        for (TextFieldWidget field : textFields) {
            field.mouseClicked(mouseX, mouseY, button);
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        this.renderBackground();

        int cx = this.width / 2;

        this.drawCenteredString(this.textRenderer, "Block Highlight Config", cx, 14, LABEL_COLOR);
        this.textRenderer.draw( "Outline", cx - 155, 36, LABEL_COLOR);
        this.textRenderer.draw( "R", cx - 155, 50, RED_COLOR);
        this.textRenderer.draw( "G", cx - 119, 50, GREEN_COLOR);
        this.textRenderer.draw( "B", cx - 83,  50, BLUE_COLOR);
        this.textRenderer.draw( "Opacity", cx - 47,  50, LABEL_COLOR);
        this.textRenderer.draw( "Thickness:", cx - 155, 94, LABEL_COLOR);
        this.textRenderer.draw( "Fill", cx + 5, 36, LABEL_COLOR);
        this.textRenderer.draw( "R", cx + 5,  50, RED_COLOR);
        this.textRenderer.draw( "G", cx + 41, 50, BLUE_COLOR);
        this.textRenderer.draw( "B", cx + 77, 50, GREEN_COLOR);
        this.textRenderer.draw( "Opacity", cx + 113, 50, LABEL_COLOR);

        for (TextFieldWidget field : textFields) {
            field.render();
        }

        super.render(mouseX, mouseY, delta);
    }

    @Override
    public void removed() {
        applyAndSave();
    }

    private void applyAndSave() {
        BlockHighlightConfig cfg = LegacyBlockHighlightMod.CONFIG;
        cfg.outlineRed   = clamp01(parseIntField(outlineR,    0)   / 255.0f);
        cfg.outlineGreen = clamp01(parseIntField(outlineG,    0)   / 255.0f);
        cfg.outlineBlue  = clamp01(parseIntField(outlineB,    0)   / 255.0f);
        cfg.outlineAlpha = clamp01(parseAlphaField(outlineA, 100) / 100.0f);
        cfg.outlineThickness = clampThickness(parseFloat(outlineThickness.getText(), 2.0f));
        cfg.fillRed   = clamp01(parseIntField(fillR, 255) / 255.0f);
        cfg.fillGreen = clamp01(parseIntField(fillG, 255) / 255.0f);
        cfg.fillBlue  = clamp01(parseIntField(fillB, 255) / 255.0f);
        cfg.fillAlpha = clamp01(parseAlphaField(fillA, 30) / 100.0f);
        cfg.save();
    }

    private static int toInt(float zeroToOne) {
        return Math.round(zeroToOne * 255);
    }

    private static int toPercent(float zeroToOne) {
        return Math.round(zeroToOne * 100);
    }

    private static int parseAlphaField(TextFieldWidget field, int fallback) {
        try {
            return Math.max(0, Math.min(100, Integer.parseInt(field.getText().trim())));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static int parseIntField(TextFieldWidget field, int fallback) {
        try {
            return Math.max(0, Math.min(255, Integer.parseInt(field.getText().trim())));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static float parseFloat(String text, float fallback) {
        try {
            return Float.parseFloat(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static float clamp01(float v) {
        return Math.max(0.0f, Math.min(1.0f, v));
    }

    private static float clampThickness(float v) {
        return Math.max(0.5f, Math.min(20.0f, v));
    }
}
