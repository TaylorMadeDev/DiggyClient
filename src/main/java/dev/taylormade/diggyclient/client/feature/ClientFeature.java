package dev.taylormade.diggyclient.client.feature;

import dev.taylormade.diggyclient.DiggyClient;

public final class ClientFeature {
    private final String name;
    private boolean enabled;

    public ClientFeature(String name) {
        this.name = name;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return;
        }

        this.enabled = enabled;
        DiggyClient.LOGGER.info("{} {}", name, enabled ? "enabled" : "disabled");
        DiggyClient.toast(name + " " + (enabled ? "enabled" : "disabled"));
    }
}
