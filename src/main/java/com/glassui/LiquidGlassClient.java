package com.glassui;

import com.glassui.screen.GlassTitleScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screen.TitleScreen;

public class LiquidGlassClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Подменяем ванильное главное меню на стеклянное
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.currentScreen instanceof TitleScreen) {
                client.setScreen(new GlassTitleScreen());
            }
        });
    }
}
