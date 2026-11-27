package me.flashyreese.mods.reeses_sodium_options.client.gui.control;

import net.minecraft.resources.Identifier;

import java.util.Locale;

public enum ControlGuide {
    BOOLEAN_OPTION,
    ENUM_OPTION,
    SLIDER,
    EDITING_SLIDER,
    TEXT_FIELD,
    COLLAPSED_LABEL,
    EXPANDED_LABEL,
    RESET_BUTTON,
    UNDO_BUTTON;

    private final Identifier factId = Identifier.fromNamespaceAndPath("reeses-sodium-options", this.name().toLowerCase(Locale.ROOT));

    public Identifier factId() {
        return this.factId;
    }
}
