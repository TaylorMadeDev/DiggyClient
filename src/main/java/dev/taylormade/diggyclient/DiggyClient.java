package dev.taylormade.diggyclient;

import dev.taylormade.diggyclient.client.feature.FeatureManager;
import dev.taylormade.diggyclient.client.render.OreOverlayRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DiggyClient implements ClientModInitializer {
    public static final String MOD_ID = "diggyclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private boolean wasNoFallKeyDown;
    private boolean wasXrayKeyDown;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
        OreOverlayRenderer.register();
    }

    private void onEndClientTick(Minecraft minecraft) {
        long window = minecraft.getWindow().handle();
        boolean noFallKeyDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_N) == GLFW.GLFW_PRESS;
        boolean xrayKeyDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_X) == GLFW.GLFW_PRESS;

        if (noFallKeyDown && !wasNoFallKeyDown) {
            FeatureManager.NO_FALL.toggle();
        }

        if (xrayKeyDown && !wasXrayKeyDown) {
            FeatureManager.XRAY.toggle();
        }

        wasNoFallKeyDown = noFallKeyDown;
        wasXrayKeyDown = xrayKeyDown;

        if (FeatureManager.NO_FALL.isEnabled() && minecraft.player != null && minecraft.hasSingleplayerServer()) {
            minecraft.player.fallDistance = 0.0F;
        }
    }

    public static void toast(String message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.sendOverlayMessage(Component.literal("DiggyClient: " + message));
        }
    }
}
