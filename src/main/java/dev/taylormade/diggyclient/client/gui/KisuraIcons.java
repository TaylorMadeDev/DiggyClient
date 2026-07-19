package dev.taylormade.diggyclient.client.gui;

import dev.taylormade.diggyclient.DiggyClient;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

public final class KisuraIcons {
    public static final FontDescription.Resource FONT = new FontDescription.Resource(
        Identifier.fromNamespaceAndPath(DiggyClient.MOD_ID, "icons")
    );

    public static final String COMBAT = "\uf05b";
    public static final String MOVEMENT = "\uf70c";
    public static final String VISUALS = "\uf06e";
    public static final String PLAYER = "\uf007";
    public static final String WORLD = "\uf0ac";
    public static final String UTILITY = "\uf0ad";
    public static final String SETTINGS = "\uf013";
    public static final String SEARCH = "\uf002";
    public static final String CLOSE = "\uf00d";
    public static final String GENERAL = "\uf1de";
    public static final String APPEARANCE = "\uf53f";
    public static final String THEME = "\uf5fd";
    public static final String ACCENT = "\uf1fb";
    public static final String SCALE = "\uf065";
    public static final String TRANSPARENCY = "\uf5fd";
    public static final String ANIMATIONS = "\uf0d0";
    public static final String KEYBINDS = "\uf11c";
    public static final String PROFILES = "\uf2bb";
    public static final String PERFORMANCE = "\uf201";
    public static final String ABOUT = "\uf05a";
    public static final String SINGLEPLAYER = "\uf04b";
    public static final String MULTIPLAYER = "\uf0c0";
    public static final String OPTIONS = "\uf1de";
    public static final String CLIENT = "\uf1b2";
    public static final String QUIT = "\uf011";

    private KisuraIcons() {
    }

    public static Component icon(String glyph) {
        return Component.literal(glyph).withStyle(style -> style.withFont(FONT).withoutShadow());
    }
}
