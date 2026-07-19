package dev.taylormade.diggyclient.client.feature;

import java.util.List;

public final class FeatureManager {
    public static final ClientFeature NO_FALL = new ClientFeature(
        "No Fall",
        "Prevents local fall damage by clearing accumulated fall distance.",
        FeatureCategory.PLAYER,
        "N"
    );
    public static final ClientFeature XRAY = new ClientFeature(
        "Ore Xray",
        "Highlights valuable ore positions with a client-side world overlay.",
        FeatureCategory.VISUALS,
        "X"
    );

    private static final List<ClientFeature> FEATURES = List.of(NO_FALL, XRAY);

    private FeatureManager() {
    }

    public static List<ClientFeature> all() {
        return FEATURES;
    }
}
