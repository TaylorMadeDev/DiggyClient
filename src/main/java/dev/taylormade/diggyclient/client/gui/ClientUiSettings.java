package dev.taylormade.diggyclient.client.gui;

public final class ClientUiSettings {
    private static boolean animations = true;
    private static int panelOpacity = 94;
    private static int uiScale = 100;

    private ClientUiSettings() {
    }

    public static boolean animations() {
        return animations;
    }

    public static void toggleAnimations() {
        animations = !animations;
    }

    public static int panelOpacity() {
        return panelOpacity;
    }

    public static void setPanelOpacity(int value) {
        panelOpacity = clamp(value, 72, 100);
    }

    public static int uiScale() {
        return uiScale;
    }

    public static void setUiScale(int value) {
        uiScale = clamp(value, 85, 115);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
