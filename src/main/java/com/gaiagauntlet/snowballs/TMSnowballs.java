package com.gaiagauntlet.snowballs;

import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;

/**
 * Logic for Snowballs has been adapted from Hexvane's plugin
 * <a href="https://github.com/gchougland/snowballs">here</a>. Thank you!
 */
public class TMSnowballs {
    private TMSnowballs() {}

    public static void setup(JavaPlugin plugin) {
        plugin.getCodecRegistry(Interaction.CODEC).register(DelayedStateChangeInteraction.ID,
            DelayedStateChangeInteraction.class, DelayedStateChangeInteraction.CODEC);

        var chunkStore = plugin.getChunkStoreRegistry();
        DelayedStateChangeComponent.setComponentType(chunkStore.registerComponent(
            DelayedStateChangeComponent.class, "DelayedStateChange", DelayedStateChangeComponent.CODEC));
        chunkStore.registerSystem(new DelayedStateChangeSystem());
    }
}
