package dev.taylormade.diggyclient;

import dev.taylormade.diggyclient.client.feature.FeatureManager;
import dev.taylormade.diggyclient.client.gui.DiggyClientScreen;
import dev.taylormade.diggyclient.client.gui.KisuraTitleScreen;
import dev.taylormade.diggyclient.client.render.OreOverlayRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DiggyClient implements ClientModInitializer {
    public static final String MOD_ID = "diggyclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private KeyMapping noFallKey;
    private KeyMapping xrayKey;
    private KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );
        noFallKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.diggyclient.toggle_no_fall", GLFW.GLFW_KEY_N, category
        ));
        xrayKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.diggyclient.toggle_xray", GLFW.GLFW_KEY_X, category
        ));
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.diggyclient.open_menu", GLFW.GLFW_KEY_U, category
        ));
        FeatureManager.NO_FALL.bindKeyMapping(noFallKey);
        FeatureManager.XRAY.bindKeyMapping(xrayKey);

        ClientLifecycleEvents.CLIENT_STARTED.register(minecraft ->
            minecraft.getWindow().setTitle("Kisura Client • Minecraft 26.1.2")
        );
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
        ScreenEvents.AFTER_INIT.register((minecraft, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                minecraft.execute(() -> {
                    if (minecraft.screen == screen) {
                        minecraft.getWindow().setTitle("Kisura Client • Minecraft 26.1.2");
                        minecraft.setScreen(new KisuraTitleScreen());
                    }
                });
            }
        });
        OreOverlayRenderer.register();
    }

    private void onEndClientTick(Minecraft minecraft) {
        if (minecraft.screen instanceof DiggyClientScreen || minecraft.screen instanceof KisuraTitleScreen) {
            minecraft.getWindow().setTitle("Kisura Client • Minecraft 26.1.2");
        }

        while (noFallKey.consumeClick()) {
            FeatureManager.NO_FALL.toggle();
        }

        while (xrayKey.consumeClick()) {
            FeatureManager.XRAY.toggle();
        }

        while (menuKey.consumeClick()) {
            if (minecraft.screen instanceof DiggyClientScreen menuScreen) {
                if (!menuScreen.isSearchFocused()) {
                    menuScreen.requestClose();
                }
            } else {
                minecraft.setScreen(new DiggyClientScreen(minecraft.screen));
            }
        }

        if (FeatureManager.NO_FALL.isEnabled() && minecraft.player != null && minecraft.hasSingleplayerServer()) {
            minecraft.player.fallDistance = 0.0F;
        }
    }

    public static void toast(String message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.sendOverlayMessage(Component.literal("Kisura Client: " + message));
        }
    }
}
