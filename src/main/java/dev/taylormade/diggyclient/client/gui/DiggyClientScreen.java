package dev.taylormade.diggyclient.client.gui;

import dev.taylormade.diggyclient.DiggyClient;
import dev.taylormade.diggyclient.client.feature.ClientFeature;
import dev.taylormade.diggyclient.client.feature.FeatureCategory;
import dev.taylormade.diggyclient.client.feature.FeatureManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class DiggyClientScreen extends Screen {
    private static final int SHADOW = 0x50000000;
    private static final int PAPER = 0xF2F3EDDF;
    private static final int PAPER_STRONG = 0xFAF7F2E8;
    private static final int PAPER_SOFT = 0xEDE9E0D2;
    private static final int PAPER_HOVER = 0xFFF9F5EC;
    private static final int INK = 0xFF211E1A;
    private static final int INK_SOFT = 0xFF514B44;
    private static final int MUTED = 0xFF80766C;
    private static final int FAINT = 0xFFA89E92;
    private static final int BORDER = 0xC89E9386;
    private static final int VERMILION = 0xFFC4382D;
    private static final int VERMILION_DARK = 0xFF9E2D25;
    private static final int VERMILION_SOFT = 0x28C4382D;
    private static final int ENABLED = 0xFF35684B;
    private static final int DISABLED = 0xFF9A9187;

    private static final Identifier CASLON_ID = id("caslon");
    private static final FontDescription.Resource CASLON = new FontDescription.Resource(CASLON_ID);
    private static final Identifier BRUSH_CIRCLE = texture("sketchcircle.png");
    private static final Identifier MOUNTAINS = texture("mountains.png");
    private static final Identifier BLOSSOM_BRANCH = texture("petalbranch.png");
    private static final Identifier RED_LINE = texture("redline.png");
    private static final Identifier TORII_GATE = texture("torrigate.png");
    private static final Identifier PETAL = texture("petals/petal3.png");
    private static final Identifier PETAL_ALT = texture("petals/petal7.png");

    private static final long OPEN_DURATION_MS = 210L;
    private static final long CLOSE_DURATION_MS = 135L;

    private final Screen parentScreen;
    private final List<CategoryHitbox> categoryHitboxes = new ArrayList<>();
    private final List<ModuleHitbox> moduleHitboxes = new ArrayList<>();
    private final List<SettingsHitbox> settingsHitboxes = new ArrayList<>();
    private FeatureCategory activeCategory = FeatureCategory.PLAYER;
    private ClientFeature selectedFeature = FeatureManager.NO_FALL;
    private EditBox searchBox;
    private Bounds closeButton;
    private Bounds settingsButton;
    private Bounds detailToggle;
    private Bounds keybindCard;
    private Bounds settingsPanel;
    private Bounds animationsToggle;
    private Bounds opacitySlider;
    private Bounds uiScaleSlider;
    private FloatingLayout lastLayout;
    private DragTarget dragTarget = DragTarget.NONE;
    private double dragAnchorX;
    private double dragAnchorY;
    private int dragStartOffsetX;
    private int dragStartOffsetY;
    private int moduleOffsetX;
    private int moduleOffsetY;
    private int detailOffsetX;
    private int detailOffsetY;
    private long animationStarted = System.currentTimeMillis();
    private boolean closing;
    private boolean awaitingKeybind;
    private boolean settingsOpen;
    private long settingsAnimationStarted;
    private SettingsSection settingsSection = SettingsSection.GENERAL;
    private int viewportWidth;
    private int viewportHeight;

    public DiggyClientScreen(Screen parentScreen) {
        super(Component.literal("Kisura Client"));
        this.parentScreen = parentScreen;
    }

    public Screen parentScreen() {
        return parentScreen;
    }

    public boolean isSearchFocused() {
        return searchBox != null && searchBox.isFocused();
    }

    public void requestClose() {
        if (!closing) {
            closing = true;
            animationStarted = System.currentTimeMillis();
            if (searchBox != null) {
                searchBox.setFocused(false);
            }
        }
    }

    @Override
    protected void init() {
        minecraft.getWindow().setTitle("Kisura Client • Minecraft 26.1.2");
        updateViewportSize();
        FloatingLayout layout = floatingLayout(1.0F);
        searchBox = new EditBox(
            font,
            layout.modules().x() + 14,
            layout.modules().y() + 47,
            layout.modules().width() - 28,
            20,
            Component.literal("Search modules")
        );
        searchBox.setBordered(false);
        searchBox.setMaxLength(48);
        searchBox.setTextColor(INK);
        searchBox.setTextColorUneditable(MUTED);
        searchBox.setHint(Component.literal("Search modules..."));
        addRenderableWidget(searchBox);
    }

    @Override
    protected void setInitialFocus() {
        // Keep U available to close the screen until the user explicitly selects search.
    }

    @Override
    public void tick() {
        super.tick();
        if (closing && System.currentTimeMillis() - animationStarted >= CLOSE_DURATION_MS) {
            minecraft.setScreen(parentScreen);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (parentScreen != null && minecraft.level == null) {
            parentScreen.extractBackground(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        float progress = animationProgress();
        FloatingLayout layout = floatingLayout(progress);
        lastLayout = layout;
        categoryHitboxes.clear();
        moduleHitboxes.clear();
        settingsHitboxes.clear();
        animationsToggle = null;
        opacitySlider = null;
        uiScaleSlider = null;

        positionSearch(layout.modules());
        drawNavigation(graphics, layout.navigation(), mouseX, mouseY);
        drawModulePanel(graphics, layout.modules(), mouseX, mouseY);
        drawDetailPanel(graphics, layout.details(), mouseX, mouseY);
        if (layout.activeModules() != null) {
            drawActiveModules(graphics, layout.activeModules());
            drawWorldCard(graphics, layout.worldCard());
        }
        drawSettingsSidebar(graphics, mouseX, mouseY);

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private void drawNavigation(GuiGraphicsExtractor graphics, Bounds nav, int mouseX, int mouseY) {
        paperPanel(graphics, nav.x(), nav.y(), nav.width(), nav.height(), 11, PAPER_STRONG);
        drawTexture(graphics, BRUSH_CIRCLE, nav.x() + 8, nav.y() + 6, 29, 29, 970, 953);
        graphics.text(font, heading("KISURA"), nav.x() + 40, nav.y() + 8, INK, false);
        graphics.text(font, "CLIENT / LOCAL", nav.x() + 40, nav.y() + 23, MUTED, false);

        int categoryX = nav.x() + 112;
        int closeWidth = 58;
        int categoryWidth = nav.width() - 112 - closeWidth;
        FeatureCategory[] categories = FeatureCategory.values();
        int pillWidth = categoryWidth / categories.length;
        boolean compactNavigation = nav.width() < 520;
        for (int index = 0; index < categories.length; index++) {
            FeatureCategory category = categories[index];
            Bounds bounds = new Bounds(categoryX + index * pillWidth, nav.y() + 6, pillWidth - 3, nav.height() - 12);
            categoryHitboxes.add(new CategoryHitbox(category, bounds));
            boolean active = category == activeCategory;
            boolean hovered = bounds.contains(mouseX, mouseY);
            if (active || hovered) {
                roundedRect(graphics, bounds.x(), bounds.y(), bounds.width(), bounds.height(), 8,
                    active ? VERMILION_SOFT : 0x1A211E1A);
            }
            int color = active ? VERMILION_DARK : hovered ? INK : INK_SOFT;
            if (compactNavigation) {
                graphics.centeredText(font, icon(category.marker()), bounds.centerX(), bounds.y() + 8, color);
            } else {
                int labelWidth = font.width(category.label());
                int contentX = bounds.centerX() - (labelWidth + 16) / 2;
                graphics.text(font, icon(category.marker()), contentX, bounds.y() + 8, color, false);
                graphics.text(font, category.label(), contentX + 16, bounds.y() + 8, color, false);
            }
            if (active) {
                graphics.fill(bounds.centerX() - 13, bounds.bottom() - 2, bounds.centerX() + 13,
                    bounds.bottom() - 1, VERMILION);
            }
        }

        settingsButton = new Bounds(nav.right() - 53, nav.y() + 8, 21, 21);
        roundedRect(graphics, settingsButton.x(), settingsButton.y(), settingsButton.width(), settingsButton.height(), 7,
            settingsOpen || settingsButton.contains(mouseX, mouseY) ? VERMILION_SOFT : 0x12000000);
        graphics.centeredText(font, icon(KisuraIcons.SETTINGS), settingsButton.centerX(), settingsButton.y() + 6,
            settingsOpen ? VERMILION_DARK : MUTED);

        closeButton = new Bounds(nav.right() - 28, nav.y() + 8, 21, 21);
        roundedRect(graphics, closeButton.x(), closeButton.y(), closeButton.width(), closeButton.height(), 7,
            closeButton.contains(mouseX, mouseY) ? VERMILION_SOFT : 0x12000000);
        graphics.centeredText(font, icon(KisuraIcons.CLOSE), closeButton.centerX(), closeButton.y() + 6,
            closeButton.contains(mouseX, mouseY) ? VERMILION_DARK : MUTED);
    }

    private void drawModulePanel(GuiGraphicsExtractor graphics, Bounds panel, int mouseX, int mouseY) {
        paperPanel(graphics, panel.x(), panel.y(), panel.width(), panel.height(), 10, PAPER);
        drawTexture(graphics, PETAL, panel.right() - 28, panel.y() + 4, 19, 20, 86, 90);
        graphics.text(font, heading(activeCategory.label()), panel.x() + 16, panel.y() + 11, INK, false);
        graphics.text(font, icon(activeCategory.marker()), panel.right() - 30, panel.y() + 13, VERMILION, false);
        drawTexture(graphics, RED_LINE, panel.x() + 14, panel.y() + 34, panel.width() - 28, 2, 1413, 21);

        int searchY = panel.y() + 42;
        roundedRect(graphics, panel.x() + 10, searchY, panel.width() - 20, 30, 7, PAPER_STRONG);
        outlineRounded(graphics, panel.x() + 10, searchY, panel.width() - 20, 30, 7,
            searchBox != null && searchBox.isFocused() ? VERMILION : BORDER, PAPER_STRONG);
        graphics.text(font, icon(KisuraIcons.SEARCH), panel.right() - 28, searchY + 9, MUTED, false);

        List<ClientFeature> visible = visibleFeatures();
        int rowY = panel.y() + 82;
        if (visible.isEmpty()) {
            int gateWidth = Math.min(86, panel.width() / 3);
            int gateHeight = gateWidth * 814 / 670;
            drawTexture(graphics, TORII_GATE, panel.centerX() - gateWidth / 2, rowY + 10,
                gateWidth, gateHeight, 670, 814);
            graphics.centeredText(font, heading("Quiet for now"), panel.centerX(), rowY + gateHeight + 18, INK_SOFT);
            graphics.centeredText(font, "This category has no modules yet", panel.centerX(),
                rowY + gateHeight + 34, MUTED);
            return;
        }

        for (ClientFeature feature : visible) {
            Bounds row = new Bounds(panel.x() + 10, rowY, panel.width() - 20, 47);
            Bounds toggle = new Bounds(row.right() - 43, row.y() + 15, 32, 17);
            boolean selected = feature == selectedFeature;
            boolean hovered = row.contains(mouseX, mouseY);
            roundedRect(graphics, row.x(), row.y(), row.width(), row.height(), 7,
                selected ? 0xFFF6E8DD : hovered ? PAPER_HOVER : PAPER_SOFT);
            if (selected) {
                graphics.fill(row.x(), row.y() + 7, row.x() + 2, row.bottom() - 7, VERMILION);
            }

            roundedRect(graphics, row.x() + 9, row.y() + 9, 29, 29, 7,
                feature.isEnabled() ? 0x2735684B : 0x1A211E1A);
            graphics.centeredText(font, icon(feature.category().marker()), row.x() + 23, row.y() + 19,
                feature.isEnabled() ? ENABLED : INK_SOFT);
            graphics.text(font, heading(feature.name()), row.x() + 47, row.y() + 8, INK, false);
            graphics.text(font, feature.category().label() + "  ·  [" + feature.keyLabel() + "]",
                row.x() + 47, row.y() + 26, MUTED, false);
            drawToggle(graphics, toggle, feature.isEnabled());
            moduleHitboxes.add(new ModuleHitbox(feature, row, toggle));
            rowY += 54;
        }
    }

    private void drawDetailPanel(GuiGraphicsExtractor graphics, Bounds panel, int mouseX, int mouseY) {
        paperPanel(graphics, panel.x(), panel.y(), panel.width(), panel.height(), 10, PAPER);
        graphics.enableScissor(panel.x() + 1, panel.y() + 1, panel.right() - 1, panel.bottom() - 1);
        drawTexture(graphics, MOUNTAINS, panel.x(), panel.bottom() - 105, panel.width(), 105, 1672, 699);
        drawTexture(graphics, BLOSSOM_BRANCH, panel.right() - 115, panel.bottom() - 91,
            116, 78, 1071, 717);
        graphics.disableScissor();

        if (selectedFeature == null) {
            drawEmptyDetails(graphics, panel);
            return;
        }

        graphics.text(font, heading(selectedFeature.name()), panel.x() + 17, panel.y() + 11, INK, false);
        graphics.text(font, icon(selectedFeature.category().marker()), panel.x() + 17, panel.y() + 30,
            VERMILION_DARK, false);
        graphics.text(font, selectedFeature.category().label(), panel.x() + 33, panel.y() + 30,
            VERMILION_DARK, false);
        detailToggle = new Bounds(panel.right() - 52, panel.y() + 15, 35, 19);
        drawToggle(graphics, detailToggle, selectedFeature.isEnabled());
        drawTexture(graphics, RED_LINE, panel.x() + 14, panel.y() + 45, panel.width() - 28, 2, 1413, 21);

        int aboutY = panel.y() + 58;
        graphics.text(font, "ABOUT", panel.x() + 16, aboutY, MUTED, false);
        roundedRect(graphics, panel.x() + 12, aboutY + 16, panel.width() - 24, 52, 7, 0xEAF8F3E9);
        graphics.textWithWordWrap(font, Component.literal(selectedFeature.description()), panel.x() + 23,
            aboutY + 27, panel.width() - 46, INK_SOFT);

        if (panel.height() < 210) {
            return;
        }

        int controlsY = aboutY + 80;
        graphics.text(font, "MODULE CONTROLS", panel.x() + 16, controlsY, MUTED, false);
        Bounds statusCard = new Bounds(panel.x() + 12, controlsY + 16, panel.width() - 24, 36);
        roundedRect(graphics, statusCard.x(), statusCard.y(), statusCard.width(), statusCard.height(), 7,
            0xEAF8F3E9);
        roundedRect(graphics, statusCard.x() + 12, statusCard.y() + 13, 8, 8, 4,
            selectedFeature.isEnabled() ? ENABLED : DISABLED);
        graphics.text(font, selectedFeature.isEnabled() ? "Enabled" : "Disabled",
            statusCard.x() + 30, statusCard.y() + 10,
            selectedFeature.isEnabled() ? ENABLED : INK_SOFT, false);
        graphics.text(font, "Local world only", statusCard.right() - 91, statusCard.y() + 10, MUTED, false);

        int cardGap = 8;
        int halfWidth = (panel.width() - 32 - cardGap) / 2;
        keybindCard = new Bounds(panel.x() + 12, statusCard.bottom() + 8, halfWidth, 44);
        Bounds scopeCard = new Bounds(keybindCard.right() + cardGap, keybindCard.y(), halfWidth, 44);
        roundedRect(graphics, keybindCard.x(), keybindCard.y(), keybindCard.width(), keybindCard.height(), 7,
            keybindCard.contains(mouseX, mouseY) ? PAPER_HOVER : 0xEAF8F3E9);
        roundedRect(graphics, scopeCard.x(), scopeCard.y(), scopeCard.width(), scopeCard.height(), 7,
            0xEAF8F3E9);
        graphics.text(font, "KEYBIND  ·  click to edit", keybindCard.x() + 11, keybindCard.y() + 8, MUTED, false);
        graphics.text(font, awaitingKeybind ? "PRESS A KEY..." : "[ " + selectedFeature.keyLabel() + " ]",
            keybindCard.x() + 11, keybindCard.y() + 24,
            awaitingKeybind ? VERMILION_DARK : INK, false);
        graphics.text(font, "SCOPE", scopeCard.x() + 11, scopeCard.y() + 8, MUTED, false);
        graphics.text(font, "Singleplayer", scopeCard.x() + 11, scopeCard.y() + 24, ENABLED, false);

        int noteY = panel.bottom() - 44;
        roundedRect(graphics, panel.x() + 12, noteY, panel.width() - 24, 30, 7, 0xDFF9F4EA);
        graphics.text(font, "Toggle with the switch · drag this panel by its heading",
            panel.x() + 23, noteY + 10, INK_SOFT, false);
    }

    private void drawEmptyDetails(GuiGraphicsExtractor graphics, Bounds panel) {
        graphics.text(font, heading("A quiet workspace"), panel.x() + 18, panel.y() + 14, INK, false);
        graphics.text(font, "SELECT A MODULE", panel.x() + 18, panel.y() + 34, VERMILION_DARK, false);
        graphics.centeredText(font, "Choose a module to reveal its controls", panel.centerX(),
            panel.y() + panel.height() / 2, INK_SOFT);
    }

    private void drawActiveModules(GuiGraphicsExtractor graphics, Bounds panel) {
        paperPanel(graphics, panel.x(), panel.y(), panel.width(), panel.height(), 9, PAPER);
        drawTexture(graphics, PETAL_ALT, panel.right() - 27, panel.y() + 3, 18, 16, 95, 83);
        graphics.text(font, heading("Active"), panel.x() + 13, panel.y() + 10, INK, false);
        graphics.text(font, icon(KisuraIcons.PERFORMANCE), panel.right() - 25, panel.y() + 12,
            VERMILION_DARK, false);
        graphics.fill(panel.x() + 12, panel.y() + 31, panel.right() - 12, panel.y() + 32, BORDER);

        List<ClientFeature> active = FeatureManager.all().stream().filter(ClientFeature::isEnabled).toList();
        int y = panel.y() + 42;
        if (active.isEmpty()) {
            graphics.text(font, "Nothing active", panel.x() + 13, y, MUTED, false);
            graphics.text(font, "Quiet state", panel.x() + 13, y + 17, FAINT, false);
            return;
        }
        for (ClientFeature feature : active) {
            roundedRect(graphics, panel.x() + 13, y + 2, 6, 6, 3, VERMILION);
            graphics.text(font, feature.name(), panel.x() + 27, y, INK_SOFT, false);
            y += 18;
        }
    }

    private void drawWorldCard(GuiGraphicsExtractor graphics, Bounds panel) {
        paperPanel(graphics, panel.x(), panel.y(), panel.width(), panel.height(), 9, PAPER);
        graphics.text(font, heading("Local"), panel.x() + 13, panel.y() + 10, INK, false);
        graphics.text(font, icon(KisuraIcons.WORLD), panel.right() - 25, panel.y() + 12,
            VERMILION_DARK, false);
        graphics.fill(panel.x() + 12, panel.y() + 31, panel.right() - 12, panel.y() + 32, BORDER);
        if (minecraft.player == null) {
            graphics.text(font, "Title preview", panel.x() + 13, panel.y() + 43, INK_SOFT, false);
            graphics.text(font, "U or menu button", panel.x() + 13, panel.y() + 59, MUTED, false);
            return;
        }
        int x = (int) Math.floor(minecraft.player.getX());
        int y = (int) Math.floor(minecraft.player.getY());
        int z = (int) Math.floor(minecraft.player.getZ());
        graphics.text(font, "X " + x + "  Y " + y, panel.x() + 13, panel.y() + 43, INK_SOFT, false);
        graphics.text(font, "Z " + z, panel.x() + 13, panel.y() + 59, INK_SOFT, false);
    }

    private void drawSettingsSidebar(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        float progress = settingsProgress();
        if (progress <= 0.01F) {
            settingsPanel = null;
            return;
        }

        int safeWidth = viewportWidth > 0 ? viewportWidth : width;
        int safeHeight = viewportHeight > 0 ? viewportHeight : height;
        int drawerWidth = Math.min(318, safeWidth - 24);
        int drawerY = safeHeight < 270 ? 47 : 67;
        int drawerHeight = Math.min(304, safeHeight - drawerY - 8);
        int drawerX = Math.round(safeWidth + 8 - (drawerWidth + 20) * progress);
        settingsPanel = new Bounds(drawerX, drawerY, drawerWidth, drawerHeight);
        paperPanel(graphics, drawerX, drawerY, drawerWidth, drawerHeight, 10, PAPER_STRONG);

        graphics.text(font, icon(KisuraIcons.SETTINGS), drawerX + 14, drawerY + 12, VERMILION_DARK, false);
        graphics.text(font, heading("Settings"), drawerX + 32, drawerY + 10, INK, false);
        graphics.text(font, "Kisura interface", drawerX + 32, drawerY + 25, MUTED, false);
        graphics.fill(drawerX + 12, drawerY + 38, drawerX + drawerWidth - 12, drawerY + 39, BORDER);

        int navigationWidth = Math.min(112, Math.max(94, drawerWidth / 3));
        int rowHeight = Math.max(9, Math.min(21, (drawerHeight - 48) / SettingsSection.values().length));
        int rowY = drawerY + 44;
        for (SettingsSection section : SettingsSection.values()) {
            Bounds row = new Bounds(drawerX + 8, rowY, navigationWidth - 12, rowHeight - 1);
            settingsHitboxes.add(new SettingsHitbox(section, row));
            boolean active = settingsSection == section;
            boolean hovered = row.contains(mouseX, mouseY);
            if (active || hovered) {
                roundedRect(graphics, row.x(), row.y(), row.width(), row.height(), 4,
                    active ? VERMILION_SOFT : 0x12000000);
            }
            graphics.text(font, icon(section.icon), row.x() + 6, row.y() + Math.max(2, (row.height() - 8) / 2),
                active ? VERMILION_DARK : MUTED, false);
            graphics.text(font, section.label, row.x() + 21, row.y() + Math.max(2, (row.height() - 8) / 2),
                active ? INK : INK_SOFT, false);
            rowY += rowHeight;
        }

        int contentX = drawerX + navigationWidth;
        graphics.fill(contentX - 1, drawerY + 45, contentX, drawerY + drawerHeight - 12, BORDER);
        drawSettingsContent(graphics, new Bounds(contentX + 10, drawerY + 48,
            drawerWidth - navigationWidth - 20, drawerHeight - 60), mouseX, mouseY);
    }

    private void drawSettingsContent(GuiGraphicsExtractor graphics, Bounds content, int mouseX, int mouseY) {
        graphics.text(font, icon(settingsSection.icon), content.x(), content.y(), VERMILION_DARK, false);
        graphics.text(font, heading(settingsSection.label), content.x() + 18, content.y() - 1, INK, false);
        int y = content.y() + 22;
        switch (settingsSection) {
            case GENERAL -> {
                animationsToggle = drawSettingToggle(graphics, content, y, "Interface animations",
                    ClientUiSettings.animations(), mouseX, mouseY);
                drawValueCard(graphics, content, y + 35, "Safety", "Singleplayer / local worlds");
            }
            case APPEARANCE -> {
                opacitySlider = drawSettingSlider(graphics, content, y, "Panel opacity",
                    ClientUiSettings.panelOpacity(), 72, 100);
                uiScaleSlider = drawSettingSlider(graphics, content, y + 42, "UI scale",
                    ClientUiSettings.uiScale(), 85, 115);
            }
            case THEME -> {
                drawValueCard(graphics, content, y, "Theme", "Washi Ivory");
                drawValueCard(graphics, content, y + 35, "Surface", "Cream paper / charcoal ink");
            }
            case ACCENT -> {
                drawValueCard(graphics, content, y, "Accent colour", "Muted vermilion");
                roundedRect(graphics, content.x(), y + 42, 24, 16, 5, VERMILION);
                roundedRect(graphics, content.x() + 31, y + 42, 24, 16, 5, VERMILION_DARK);
                roundedRect(graphics, content.x() + 62, y + 42, 24, 16, 5, 0xFF6F493F);
            }
            case UI_SCALE -> uiScaleSlider = drawSettingSlider(graphics, content, y, "Interface scale",
                ClientUiSettings.uiScale(), 85, 115);
            case TRANSPARENCY -> opacitySlider = drawSettingSlider(graphics, content, y, "Panel opacity",
                ClientUiSettings.panelOpacity(), 72, 100);
            case ANIMATIONS -> animationsToggle = drawSettingToggle(graphics, content, y,
                "Subtle motion", ClientUiSettings.animations(), mouseX, mouseY);
            case KEYBINDS -> {
                drawValueCard(graphics, content, y, "Open / close client", "U");
                drawValueCard(graphics, content, y + 35, "Edit module binds", "Select a module");
            }
            case PROFILES -> {
                drawValueCard(graphics, content, y, "Active profile", "Default");
                drawValueCard(graphics, content, y + 35, "Storage", "Local client settings");
            }
            case PERFORMANCE -> {
                drawValueCard(graphics, content, y, "Backdrop blur", "Disabled");
                drawValueCard(graphics, content, y + 35, "Petal pool", "28 reused sprites");
            }
            case ABOUT -> {
                drawValueCard(graphics, content, y, "Kisura Client", "Version 0.1");
                drawValueCard(graphics, content, y + 35, "Runtime", "Fabric 26.1.2 / Modern UI");
            }
        }
    }

    private Bounds drawSettingToggle(GuiGraphicsExtractor graphics, Bounds content, int y, String label,
                                     boolean enabled, int mouseX, int mouseY) {
        Bounds card = new Bounds(content.x(), y, content.width(), 29);
        roundedRect(graphics, card.x(), card.y(), card.width(), card.height(), 6,
            card.contains(mouseX, mouseY) ? PAPER_HOVER : PAPER_SOFT);
        graphics.text(font, label, card.x() + 9, card.y() + 10, INK_SOFT, false);
        Bounds toggle = new Bounds(card.right() - 37, card.y() + 6, 29, 17);
        drawToggle(graphics, toggle, enabled);
        return toggle;
    }

    private Bounds drawSettingSlider(GuiGraphicsExtractor graphics, Bounds content, int y, String label,
                                     int value, int min, int max) {
        graphics.text(font, label, content.x(), y, INK_SOFT, false);
        graphics.text(font, value + "%", content.right() - 29, y, MUTED, false);
        Bounds slider = new Bounds(content.x(), y + 17, content.width(), 12);
        int trackY = slider.y() + 5;
        graphics.fill(slider.x(), trackY, slider.right(), trackY + 2, 0x309E9386);
        int knobX = slider.x() + Math.round((value - min) / (float) (max - min) * slider.width());
        graphics.fill(slider.x(), trackY, knobX, trackY + 2, VERMILION);
        roundedRect(graphics, knobX - 4, slider.y() + 2, 8, 8, 4, PAPER_STRONG);
        outlineRounded(graphics, knobX - 4, slider.y() + 2, 8, 8, 4, VERMILION, PAPER_STRONG);
        return slider;
    }

    private void drawValueCard(GuiGraphicsExtractor graphics, Bounds content, int y, String label, String value) {
        roundedRect(graphics, content.x(), y, content.width(), 29, 6, PAPER_SOFT);
        graphics.text(font, label, content.x() + 9, y + 5, MUTED, false);
        graphics.text(font, value, content.x() + 9, y + 17, INK_SOFT, false);
    }

    private void drawToggle(GuiGraphicsExtractor graphics, Bounds bounds, boolean enabled) {
        roundedRect(graphics, bounds.x(), bounds.y(), bounds.width(), bounds.height(), bounds.height() / 2,
            enabled ? VERMILION : 0xFFB7AEA4);
        int knob = bounds.height() - 6;
        int knobX = enabled ? bounds.right() - knob - 3 : bounds.x() + 3;
        roundedRect(graphics, knobX, bounds.y() + 3, knob, knob, knob / 2, 0xFFF9F5EC);
    }

    private void paperPanel(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
                            int radius, int color) {
        roundedRect(graphics, x + 3, y + 5, width, height, radius, SHADOW);
        roundedRect(graphics, x, y, width, height, radius, BORDER);
        roundedRect(graphics, x + 1, y + 1, width - 2, height - 2, radius - 1,
            withOpacity(color, ClientUiSettings.panelOpacity()));
    }

    private List<ClientFeature> visibleFeatures() {
        String query = searchBox == null ? "" : searchBox.getValue().trim().toLowerCase(Locale.ROOT);
        return FeatureManager.all().stream()
            .filter(feature -> !query.isEmpty() || feature.category() == activeCategory)
            .filter(feature -> query.isEmpty()
                || feature.name().toLowerCase(Locale.ROOT).contains(query)
                || feature.description().toLowerCase(Locale.ROOT).contains(query)
                || feature.category().label().toLowerCase(Locale.ROOT).contains(query))
            .toList();
    }

    private void selectCategory(FeatureCategory category) {
        activeCategory = category;
        awaitingKeybind = false;
        if (searchBox != null) {
            searchBox.setValue("");
        }
        List<ClientFeature> visible = visibleFeatures();
        selectedFeature = visible.isEmpty() ? null : visible.getFirst();
    }

    private void positionSearch(Bounds modulePanel) {
        if (searchBox == null) {
            return;
        }
        searchBox.setX(modulePanel.x() + 14);
        searchBox.setY(modulePanel.y() + 48);
        searchBox.setWidth(modulePanel.width() - 28);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        double mouseX = event.x();
        double mouseY = event.y();
        if (searchBox != null && searchBox.isMouseOver(mouseX, mouseY)) {
            return super.mouseClicked(event, doubleClick);
        }
        if (searchBox != null) {
            searchBox.setFocused(false);
        }

        if (settingsButton != null && settingsButton.contains(mouseX, mouseY)) {
            settingsOpen = !settingsOpen;
            settingsAnimationStarted = System.currentTimeMillis();
            return true;
        }
        if (settingsPanel != null && settingsPanel.contains(mouseX, mouseY)) {
            for (SettingsHitbox hitbox : settingsHitboxes) {
                if (hitbox.bounds().contains(mouseX, mouseY)) {
                    settingsSection = hitbox.section();
                    return true;
                }
            }
            if (animationsToggle != null && animationsToggle.contains(mouseX, mouseY)) {
                ClientUiSettings.toggleAnimations();
                return true;
            }
            if (opacitySlider != null && opacitySlider.contains(mouseX, mouseY)) {
                ClientUiSettings.setPanelOpacity(sliderValue(opacitySlider, mouseX, 72, 100));
                return true;
            }
            if (uiScaleSlider != null && uiScaleSlider.contains(mouseX, mouseY)) {
                ClientUiSettings.setUiScale(sliderValue(uiScaleSlider, mouseX, 85, 115));
                return true;
            }
            return true;
        }

        if (closeButton != null && closeButton.contains(mouseX, mouseY)) {
            requestClose();
            return true;
        }
        for (CategoryHitbox hitbox : categoryHitboxes) {
            if (hitbox.bounds().contains(mouseX, mouseY)) {
                selectCategory(hitbox.category());
                return true;
            }
        }
        for (ModuleHitbox hitbox : moduleHitboxes) {
            if (hitbox.toggle().contains(mouseX, mouseY)) {
                selectedFeature = hitbox.feature();
                hitbox.feature().toggle();
                return true;
            }
            if (hitbox.row().contains(mouseX, mouseY)) {
                selectedFeature = hitbox.feature();
                awaitingKeybind = false;
                return true;
            }
        }
        if (detailToggle != null && detailToggle.contains(mouseX, mouseY) && selectedFeature != null) {
            selectedFeature.toggle();
            return true;
        }
        if (keybindCard != null && keybindCard.contains(mouseX, mouseY) && selectedFeature != null) {
            awaitingKeybind = true;
            return true;
        }
        if (lastLayout != null && lastLayout.modules().headerContains(mouseX, mouseY)) {
            startDrag(DragTarget.MODULES, mouseX, mouseY, moduleOffsetX, moduleOffsetY);
            return true;
        }
        if (lastLayout != null && lastLayout.details().headerContains(mouseX, mouseY)) {
            startDrag(DragTarget.DETAILS, mouseX, mouseY, detailOffsetX, detailOffsetY);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragTarget == DragTarget.NONE) {
            return super.mouseDragged(event, dragX, dragY);
        }
        int nextX = dragStartOffsetX + (int) Math.round(event.x() - dragAnchorX);
        int nextY = dragStartOffsetY + (int) Math.round(event.y() - dragAnchorY);
        if (dragTarget == DragTarget.MODULES) {
            moduleOffsetX = clamp(nextX, -width / 3, width / 3);
            moduleOffsetY = clamp(nextY, -height / 3, height / 3);
        } else {
            detailOffsetX = clamp(nextX, -width / 3, width / 3);
            detailOffsetY = clamp(nextY, -height / 3, height / 3);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragTarget != DragTarget.NONE) {
            dragTarget = DragTarget.NONE;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (awaitingKeybind && selectedFeature != null) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
                awaitingKeybind = false;
                return true;
            }
            selectedFeature.rebind(event.key());
            minecraft.options.save();
            awaitingKeybind = false;
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_U && !isSearchFocused()) {
            requestClose();
            return true;
        }
        return super.keyPressed(event);
    }

    private void startDrag(DragTarget target, double mouseX, double mouseY, int offsetX, int offsetY) {
        dragTarget = target;
        dragAnchorX = mouseX;
        dragAnchorY = mouseY;
        dragStartOffsetX = offsetX;
        dragStartOffsetY = offsetY;
    }

    @Override
    public void onClose() {
        requestClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private float animationProgress() {
        if (!ClientUiSettings.animations()) {
            return closing ? 0.0F : 1.0F;
        }
        long elapsed = System.currentTimeMillis() - animationStarted;
        float linear = closing
            ? 1.0F - Math.min(1.0F, elapsed / (float) CLOSE_DURATION_MS)
            : Math.min(1.0F, elapsed / (float) OPEN_DURATION_MS);
        return 1.0F - (1.0F - linear) * (1.0F - linear);
    }

    private float settingsProgress() {
        if (!ClientUiSettings.animations()) {
            return settingsOpen ? 1.0F : 0.0F;
        }
        float linear = Math.min(1.0F,
            (System.currentTimeMillis() - settingsAnimationStarted) / 165.0F);
        float eased = 1.0F - (1.0F - linear) * (1.0F - linear);
        return settingsOpen ? eased : 1.0F - eased;
    }

    private static int sliderValue(Bounds slider, double mouseX, int min, int max) {
        float ratio = (float) ((mouseX - slider.x()) / slider.width());
        ratio = Math.max(0.0F, Math.min(1.0F, ratio));
        return Math.round(min + (max - min) * ratio);
    }

    private FloatingLayout floatingLayout(float progress) {
        int safeWidth = viewportWidth > 0 ? viewportWidth : width;
        int safeHeight = viewportHeight > 0 ? viewportHeight : height;
        int navWidth = Math.min(720, safeWidth - 24);
        int navX = (safeWidth - navWidth) / 2;
        int slide = Math.round((1.0F - progress) * 16.0F);
        Bounds navigation = new Bounds(navX, 13 - slide, navWidth, 41);

        boolean showSide = safeWidth >= 790;
        int gap = 12;
        int sideWidth = showSide ? 138 : 0;
        int availableWidth = safeWidth - 24;
        int modulesWidth = safeWidth < 600
            ? Math.min(190, Math.max(156, availableWidth * 45 / 100))
            : Math.min(246, Math.max(206, (safeWidth - 60) / 3));
        int detailsWidth = safeWidth < 600
            ? availableWidth - gap - modulesWidth
            : Math.min(328, Math.max(270, safeWidth - modulesWidth - sideWidth - 74));
        int totalWidth = modulesWidth + gap + detailsWidth + (showSide ? gap + sideWidth : 0);
        if (totalWidth > safeWidth - 24) {
            detailsWidth -= totalWidth - (safeWidth - 24);
            totalWidth = safeWidth - 24;
        }
        int startX = (safeWidth - totalWidth) / 2;
        int panelY = (safeHeight < 270 ? 50 : 68) + slide;
        int panelHeight = Math.min(318, safeHeight - panelY - 8);

        Bounds modules = new Bounds(startX + moduleOffsetX, panelY + moduleOffsetY, modulesWidth, panelHeight);
        int detailBaseX = startX + modulesWidth + gap;
        Bounds details = new Bounds(detailBaseX + detailOffsetX, panelY + detailOffsetY,
            detailsWidth, panelHeight);
        Bounds active = null;
        Bounds world = null;
        if (showSide) {
            int sideX = startX + modulesWidth + gap + detailsWidth + gap;
            active = new Bounds(sideX, panelY, sideWidth, 124);
            world = new Bounds(sideX, panelY + 136, sideWidth, 86);
        }
        return new FloatingLayout(navigation, modules, details, active, world);
    }

    private void updateViewportSize() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer scaleX = stack.mallocFloat(1);
            FloatBuffer scaleY = stack.mallocFloat(1);
            GLFW.glfwGetWindowContentScale(minecraft.getWindow().handle(), scaleX, scaleY);
            viewportWidth = Math.min(width, Math.round(width / Math.max(1.0F, scaleX.get(0))));
            viewportHeight = Math.min(height, Math.round(height / Math.max(1.0F, scaleY.get(0))));
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(DiggyClient.MOD_ID, path);
    }

    private static Identifier texture(String path) {
        return id("textures/ui/" + path);
    }

    private static Component heading(String text) {
        return Component.literal(text).withStyle(style -> style.withFont(CASLON).withoutShadow());
    }

    private static Component icon(String glyph) {
        return KisuraIcons.icon(glyph);
    }

    private static int withOpacity(int color, int percent) {
        int alpha = (color >>> 24) * percent / 100;
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    private static void drawTexture(GuiGraphicsExtractor graphics, Identifier texture,
                                    int x, int y, int width, int height, int textureWidth, int textureHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F,
            width, height, textureWidth, textureHeight);
    }

    private static void roundedRect(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
                                    int radius, int color) {
        if (width <= 0 || height <= 0) {
            return;
        }
        int r = Math.min(radius, Math.min(width, height) / 2);
        graphics.fill(x, y + r, x + width, y + height - r, color);
        for (int row = 0; row < r; row++) {
            double dy = r - row - 0.5;
            int inset = (int) Math.ceil(r - Math.sqrt(r * r - dy * dy));
            graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
            graphics.fill(x + inset, y + height - row - 1, x + width - inset, y + height - row, color);
        }
    }

    private static void outlineRounded(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
                                       int radius, int borderColor, int fillColor) {
        roundedRect(graphics, x, y, width, height, radius, borderColor);
        roundedRect(graphics, x + 1, y + 1, width - 2, height - 2, Math.max(1, radius - 1), fillColor);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private enum DragTarget {
        NONE,
        MODULES,
        DETAILS
    }

    private record FloatingLayout(Bounds navigation, Bounds modules, Bounds details,
                                  Bounds activeModules, Bounds worldCard) {
    }

    private record Bounds(int x, int y, int width, int height) {
        private boolean contains(double pointX, double pointY) {
            return pointX >= x && pointX < right() && pointY >= y && pointY < bottom();
        }

        private boolean headerContains(double pointX, double pointY) {
            return pointX >= x && pointX < right() && pointY >= y && pointY < y + 38;
        }

        private int right() {
            return x + width;
        }

        private int bottom() {
            return y + height;
        }

        private int centerX() {
            return x + width / 2;
        }
    }

    private enum SettingsSection {
        GENERAL("General", KisuraIcons.GENERAL),
        APPEARANCE("Appearance", KisuraIcons.APPEARANCE),
        THEME("Theme", KisuraIcons.THEME),
        ACCENT("Accent", KisuraIcons.ACCENT),
        UI_SCALE("UI Scale", KisuraIcons.SCALE),
        TRANSPARENCY("Transparency", KisuraIcons.TRANSPARENCY),
        ANIMATIONS("Animations", KisuraIcons.ANIMATIONS),
        KEYBINDS("Keybinds", KisuraIcons.KEYBINDS),
        PROFILES("Profiles", KisuraIcons.PROFILES),
        PERFORMANCE("Performance", KisuraIcons.PERFORMANCE),
        ABOUT("About", KisuraIcons.ABOUT);

        private final String label;
        private final String icon;

        SettingsSection(String label, String icon) {
            this.label = label;
            this.icon = icon;
        }
    }

    private record SettingsHitbox(SettingsSection section, Bounds bounds) {
    }

    private record CategoryHitbox(FeatureCategory category, Bounds bounds) {
    }

    private record ModuleHitbox(ClientFeature feature, Bounds row, Bounds toggle) {
    }
}
