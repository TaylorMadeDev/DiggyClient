package dev.taylormade.diggyclient.client.gui;

import dev.taylormade.diggyclient.DiggyClient;
import icyllis.modernui.mc.SimpleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Minecraft host for the Kisura Modern UI fragment.
 *
 * <p>The visual tree lives in {@link KisuraClientFragment}; keeping this small
 * host class preserves the existing U-key and title-screen integration while
 * routing rendering and input through Modern UI.</p>
 */
public final class DiggyClientScreen extends SimpleScreen {
    private static final Identifier MOUNTAINS = texture("mountains.png");
    private static final Identifier BLOSSOM_BRANCH = texture("petalbranch.png");

    private final Screen parentScreen;
    private final KisuraClientFragment clientFragment;

    public DiggyClientScreen(Screen parentScreen) {
        this(parentScreen, new KisuraClientFragment());
    }

    private DiggyClientScreen(Screen parentScreen, KisuraClientFragment fragment) {
        super(fragment, fragment, parentScreen, Component.literal("Kisura Client"));
        this.parentScreen = parentScreen;
        this.clientFragment = fragment;
        fragment.attachHost(this);
    }

    public Screen parentScreen() {
        return parentScreen;
    }

    public boolean isSearchFocused() {
        return clientFragment.isSearchFocused();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (parentScreen != null && minecraft.level == null) {
            parentScreen.extractBackground(graphics, mouseX, mouseY, partialTick);
            int mountainHeight = Math.min(height / 2, width * 699 / 1672);
            graphics.blit(RenderPipelines.GUI_TEXTURED, MOUNTAINS,
                0, height - mountainHeight, 0.0F, 0.0F,
                width, mountainHeight, 1672, 699);
            int branchWidth = Math.min(360, width / 3);
            int branchHeight = branchWidth * 717 / 1071;
            graphics.blit(RenderPipelines.GUI_TEXTURED, BLOSSOM_BRANCH,
                width - branchWidth, 0, 0.0F, 0.0F,
                branchWidth, branchHeight, 1071, 717);
        }
    }

    public void requestClose() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> minecraft.setScreen(parentScreen));
    }

    private static Identifier texture(String path) {
        return Identifier.fromNamespaceAndPath(DiggyClient.MOD_ID, "textures/ui/" + path);
    }
}
