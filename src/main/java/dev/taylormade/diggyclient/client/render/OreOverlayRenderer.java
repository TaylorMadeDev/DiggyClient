package dev.taylormade.diggyclient.client.render;

import dev.taylormade.diggyclient.DiggyClient;

public final class OreOverlayRenderer {
    private OreOverlayRenderer() {
    }

    public static void register() {
        DiggyClient.LOGGER.info("Ore xray overlay hook registered as a 26.1.2 extension point");
    }
}
