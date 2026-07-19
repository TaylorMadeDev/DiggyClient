package dev.taylormade.diggyclient.client.gui;

import dev.taylormade.diggyclient.DiggyClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class KisuraTitleScreen extends Screen {
    private static final int IVORY = 0xFFF4EFE5;
    private static final int PAPER = 0xF7FAF6EE;
    private static final int PAPER_HOVER = 0xFFFFFBF3;
    private static final int INK = 0xFF211E1A;
    private static final int MUTED = 0xFF71685F;
    private static final int BORDER = 0xB29E9386;
    private static final int VERMILION = 0xFFC4382D;
    private static final int VERMILION_SOFT = 0x24C4382D;
    private static final int SHADOW = 0x30000000;

    private static final FontDescription.Resource CASLON = new FontDescription.Resource(id("caslon"));
    private static final Identifier CLOUDS = texture("clouds.png");
    private static final Identifier MOUNTAINS = texture("mountains.png");
    private static final Identifier VILLAGE = texture("village.png");
    private static final Identifier BRANCH = texture("petalbranch.png");
    private static final Identifier BRUSH_CIRCLE = texture("sketchcircle.png");
    private static final Identifier RED_LINE = texture("redline.png");
    private static final Identifier[] PETAL_TEXTURES = new Identifier[9];
    private static final int[] PETAL_WIDTHS = {86, 72, 77, 105, 65, 73, 95, 96, 96};
    private static final int[] PETAL_HEIGHTS = {90, 56, 85, 69, 67, 66, 83, 57, 69};
    private static final int PETAL_COUNT = 28;

    static {
        for (int i = 0; i < PETAL_TEXTURES.length; i++) {
            PETAL_TEXTURES[i] = texture("petals/petal" + (i + 1) + ".png");
        }
    }

    private final Random random = new Random(0x4B4953555241L);
    private final Petal[] petals = new Petal[PETAL_COUNT];
    private final List<MenuButton> buttons = new ArrayList<>();
    private long openedAt;

    public KisuraTitleScreen() {
        super(Component.literal("Kisura Client"));
    }

    @Override
    protected void init() {
        minecraft.getWindow().setTitle("Kisura Client • Minecraft 26.1.2");
        openedAt = System.currentTimeMillis();
        buttons.clear();
        int buttonWidth = Math.min(174, Math.max(132, width / 3));
        int buttonHeight = height < 260 ? 21 : 24;
        int gap = height < 260 ? 5 : 7;
        int totalHeight = buttonHeight * 5 + gap * 4;
        int x = Math.max(18, Math.min(42, width / 12));
        int y = height < 260 ? 58 : Math.max(76, (height - totalHeight) / 2 + 18);
        if (y + totalHeight > height - 22) {
            y = Math.max(58, height - 10 - totalHeight);
        }
        buttons.add(new MenuButton(KisuraIcons.SINGLEPLAYER, "Singleplayer", MenuAction.SINGLEPLAYER,
            new Bounds(x, y, buttonWidth, buttonHeight)));
        buttons.add(new MenuButton(KisuraIcons.MULTIPLAYER, "Multiplayer", MenuAction.MULTIPLAYER,
            new Bounds(x, y + (buttonHeight + gap), buttonWidth, buttonHeight)));
        buttons.add(new MenuButton(KisuraIcons.OPTIONS, "Options", MenuAction.OPTIONS,
            new Bounds(x, y + (buttonHeight + gap) * 2, buttonWidth, buttonHeight)));
        buttons.add(new MenuButton(KisuraIcons.CLIENT, "Open Kisura Client", MenuAction.CLIENT,
            new Bounds(x, y + (buttonHeight + gap) * 3, buttonWidth, buttonHeight)));
        buttons.add(new MenuButton(KisuraIcons.QUIT, "Quit Game", MenuAction.QUIT,
            new Bounds(x, y + (buttonHeight + gap) * 4, buttonWidth, buttonHeight)));

        for (int i = 0; i < petals.length; i++) {
            petals[i] = new Petal();
            resetPetal(petals[i], true);
        }
    }

    @Override
    public void tick() {
        if (!ClientUiSettings.animations()) {
            return;
        }
        for (Petal petal : petals) {
            petal.phase += petal.phaseSpeed;
            petal.x += petal.drift + (float) Math.sin(petal.phase) * 0.16F;
            petal.y += petal.speed;
            if (petal.y > height + 24 || petal.x < -35 || petal.x > width + 35) {
                resetPetal(petal, false);
            }
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, IVORY);
        drawTexture(graphics, CLOUDS, 0, 0, width, Math.max(58, height / 3), 1914, 351);
        int mountainHeight = Math.max(88, Math.min(190, height / 2));
        drawTexture(graphics, MOUNTAINS, width / 5, height - mountainHeight - 31,
            width - width / 5, mountainHeight, 1672, 699);
        int villageHeight = Math.max(65, Math.min(130, width * 427 / 1920));
        drawTexture(graphics, VILLAGE, 0, height - villageHeight, width, villageHeight, 1920, 427);
        int branchWidth = Math.min(260, Math.max(115, width / 3));
        int branchHeight = branchWidth * 717 / 1071;
        drawTexture(graphics, BRANCH, width - branchWidth, 7, branchWidth, branchHeight, 1071, 717);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        drawPetals(graphics, partialTick);
        drawBrand(graphics);

        float progress = ClientUiSettings.animations()
            ? ease(Math.min(1.0F, (System.currentTimeMillis() - openedAt) / 260.0F))
            : 1.0F;
        int slide = Math.round((1.0F - progress) * -18.0F);
        graphics.pose().pushMatrix();
        graphics.pose().translate(slide, 0.0F);
        for (MenuButton button : buttons) {
            drawButton(graphics, button, mouseX - slide, mouseY);
        }
        graphics.pose().popMatrix();

        graphics.text(font, Component.literal("Kisura Client  v0.1").withStyle(style -> style.withFont(CASLON)),
            12, height - 16, INK, false);
        graphics.text(font, "Minecraft 26.1.2  •  Fabric  •  Local utilities", 114, height - 15, MUTED, false);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private void drawBrand(GuiGraphicsExtractor graphics) {
        int x = Math.max(18, Math.min(42, width / 12));
        drawTexture(graphics, BRUSH_CIRCLE, x - 4, 14, 52, 52, 970, 953);
        roundedRect(graphics, x + 3, 18, 34, 34, 17, VERMILION_SOFT);
        graphics.centeredText(font, Component.literal("K").withStyle(style -> style.withFont(CASLON)),
            x + 20, 30, VERMILION);
        graphics.text(font, Component.literal("KISURA").withStyle(style -> style.withFont(CASLON)),
            x + 49, 22, INK, false);
        graphics.text(font, "CLIENT  /  LOCAL", x + 49, 39, MUTED, false);
        drawTexture(graphics, RED_LINE, x + 49, 53, Math.min(118, width / 3), 2, 1413, 21);
    }

    private void drawPetals(GuiGraphicsExtractor graphics, float partialTick) {
        if (!ClientUiSettings.animations()) {
            return;
        }
        for (Petal petal : petals) {
            int x = Math.round(petal.x + petal.drift * partialTick);
            int y = Math.round(petal.y + petal.speed * partialTick);
            int tint = ((int) (petal.opacity * 255.0F) << 24) | 0x00FFFFFF;
            graphics.blit(RenderPipelines.GUI_TEXTURED, PETAL_TEXTURES[petal.variant], x, y,
                0.0F, 0.0F, petal.size, petal.size, PETAL_WIDTHS[petal.variant],
                PETAL_HEIGHTS[petal.variant], tint);
        }
    }

    private void drawButton(GuiGraphicsExtractor graphics, MenuButton button, int mouseX, int mouseY) {
        Bounds bounds = button.bounds();
        boolean hovered = bounds.contains(mouseX, mouseY);
        roundedRect(graphics, bounds.x() + 2, bounds.y() + 3, bounds.width(), bounds.height(), 5, SHADOW);
        roundedRect(graphics, bounds.x(), bounds.y(), bounds.width(), bounds.height(), 5, BORDER);
        roundedRect(graphics, bounds.x() + 1, bounds.y() + 1, bounds.width() - 2, bounds.height() - 2, 4,
            hovered ? PAPER_HOVER : PAPER);
        if (hovered) {
            graphics.fill(bounds.x(), bounds.y() + 5, bounds.x() + 2, bounds.bottom() - 5, VERMILION);
            roundedRect(graphics, bounds.x() + 1, bounds.y() + 1, bounds.width() - 2, bounds.height() - 2, 4,
                VERMILION_SOFT);
        }
        graphics.text(font, KisuraIcons.icon(button.icon()), bounds.x() + 11, bounds.y() + (bounds.height() - 8) / 2,
            hovered ? VERMILION : MUTED, false);
        graphics.text(font, button.label(), bounds.x() + 31, bounds.y() + (bounds.height() - 8) / 2,
            hovered ? INK : 0xFF3D3832, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            for (MenuButton button : buttons) {
                if (button.bounds().contains(event.x(), event.y())) {
                    activate(button.action());
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_U) {
            minecraft.setScreen(new DiggyClientScreen(this));
            return true;
        }
        return super.keyPressed(event);
    }

    private void activate(MenuAction action) {
        switch (action) {
            case SINGLEPLAYER -> minecraft.setScreen(new SelectWorldScreen(this));
            case MULTIPLAYER -> minecraft.setScreen(new JoinMultiplayerScreen(this));
            case OPTIONS -> minecraft.setScreen(new OptionsScreen(this, minecraft.options, false));
            case CLIENT -> minecraft.setScreen(new DiggyClientScreen(this));
            case QUIT -> minecraft.stop();
        }
    }

    private void resetPetal(Petal petal, boolean initial) {
        petal.variant = random.nextInt(PETAL_TEXTURES.length);
        petal.size = 5 + random.nextInt(9);
        petal.x = random.nextFloat() * Math.max(1, width);
        petal.y = initial ? random.nextFloat() * Math.max(1, height) : -18.0F - random.nextFloat() * 48.0F;
        petal.speed = 0.35F + random.nextFloat() * 0.65F;
        petal.drift = -0.18F + random.nextFloat() * 0.36F;
        petal.phase = random.nextFloat() * 6.28318F;
        petal.phaseSpeed = 0.035F + random.nextFloat() * 0.06F;
        petal.opacity = 0.48F + random.nextFloat() * 0.42F;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void removed() {
        buttons.clear();
        super.removed();
    }

    private static float ease(float value) {
        return 1.0F - (1.0F - value) * (1.0F - value);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(DiggyClient.MOD_ID, path);
    }

    private static Identifier texture(String path) {
        return id("textures/ui/" + path);
    }

    private static void drawTexture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y,
                                    int width, int height, int textureWidth, int textureHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F,
            width, height, textureWidth, textureHeight);
    }

    private static void roundedRect(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
                                    int radius, int color) {
        int r = Math.min(radius, Math.min(width, height) / 2);
        graphics.fill(x, y + r, x + width, y + height - r, color);
        for (int row = 0; row < r; row++) {
            double dy = r - row - 0.5;
            int inset = (int) Math.ceil(r - Math.sqrt(r * r - dy * dy));
            graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
            graphics.fill(x + inset, y + height - row - 1, x + width - inset,
                y + height - row, color);
        }
    }

    private enum MenuAction {
        SINGLEPLAYER,
        MULTIPLAYER,
        OPTIONS,
        CLIENT,
        QUIT
    }

    private record Bounds(int x, int y, int width, int height) {
        int bottom() {
            return y + height;
        }

        boolean contains(double px, double py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }
    }

    private record MenuButton(String icon, String label, MenuAction action, Bounds bounds) {
    }

    private static final class Petal {
        private float x;
        private float y;
        private float speed;
        private float drift;
        private float phase;
        private float phaseSpeed;
        private float opacity;
        private int size;
        private int variant;
    }
}
