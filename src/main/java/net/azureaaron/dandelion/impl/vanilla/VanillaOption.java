package net.azureaaron.dandelion.impl.vanilla;

import net.minecraft.client.gui.layouts.LayoutElement;

import java.util.function.Predicate;

/**
 *
 * @param widget
 * @param searchTester the string passed is already lowercase and trimmed.
 */
public record VanillaOption(LayoutElement widget, Predicate<String> searchTester) {
}
