package dev.taylormade.diggyclient.client.feature;

import dev.taylormade.diggyclient.client.gui.KisuraIcons;

public enum FeatureCategory {
    COMBAT("Combat", KisuraIcons.COMBAT),
    MOVEMENT("Movement", KisuraIcons.MOVEMENT),
    VISUALS("Visuals", KisuraIcons.VISUALS),
    PLAYER("Player", KisuraIcons.PLAYER),
    WORLD("World", KisuraIcons.WORLD),
    UTILITY("Utility", KisuraIcons.UTILITY);

    private final String label;
    private final String marker;

    FeatureCategory(String label, String marker) {
        this.label = label;
        this.marker = marker;
    }

    public String label() {
        return label;
    }

    public String marker() {
        return marker;
    }
}
