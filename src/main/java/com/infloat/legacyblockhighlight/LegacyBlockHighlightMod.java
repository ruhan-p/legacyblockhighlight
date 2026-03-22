package com.infloat.legacyblockhighlight;

import com.infloat.legacyblockhighlight.config.BlockHighlightConfig;
import com.infloat.legacyblockhighlight.gui.BlockHighlightConfigScreen;
import net.fabricmc.api.ModInitializer;
import net.legacyfabric.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.legacyfabric.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.input.Keyboard;

public class LegacyBlockHighlightMod implements ModInitializer {

    public static BlockHighlightConfig CONFIG;

    private static KeyBinding openConfigKey;

    @Override
    public void onInitialize() {
        CONFIG = BlockHighlightConfig.load();

        openConfigKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.legacyblockhighlight.open_config",
                        Keyboard.KEY_H,
                        "key.categories.legacyblockhighlight"
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfigKey.wasPressed()) {
                client.setScreen(new BlockHighlightConfigScreen(client.currentScreen));
            }
        });
    }
}
