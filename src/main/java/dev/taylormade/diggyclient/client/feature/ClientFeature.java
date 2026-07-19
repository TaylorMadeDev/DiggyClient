package dev.taylormade.diggyclient.client.feature;

import com.mojang.blaze3d.platform.InputConstants;
import dev.taylormade.diggyclient.DiggyClient;
import net.minecraft.client.KeyMapping;

public final class ClientFeature {
    private final String name;
    private final String description;
    private final FeatureCategory category;
    private final String defaultKeyLabel;
    private KeyMapping keyMapping;
    private boolean enabled;

    public ClientFeature(String name, String description, FeatureCategory category, String keyLabel) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.defaultKeyLabel = keyLabel;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public FeatureCategory category() {
        return category;
    }

    public String keyLabel() {
        return keyMapping == null ? defaultKeyLabel : keyMapping.getTranslatedKeyMessage().getString();
    }

    public void bindKeyMapping(KeyMapping keyMapping) {
        this.keyMapping = keyMapping;
    }

    public void rebind(int keyCode) {
        if (keyMapping == null) {
            return;
        }
        keyMapping.setKey(InputConstants.Type.KEYSYM.getOrCreate(keyCode));
        KeyMapping.resetMapping();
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
