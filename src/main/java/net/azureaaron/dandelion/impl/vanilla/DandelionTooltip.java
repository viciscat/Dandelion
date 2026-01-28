package net.azureaaron.dandelion.impl.vanilla;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.Collection;
import java.util.List;

public class DandelionTooltip extends Tooltip {

	private final List<Component> tooltip;

	public DandelionTooltip(List<Component> tooltip) {
		super(CommonComponents.EMPTY, null);
		this.tooltip = tooltip;
	}

	public List<FormattedCharSequence> toCharSequence(Minecraft minecraft) {
		Language language = Language.getInstance();
		if (this.cachedTooltip == null || language != this.splitWithLanguage) {
			this.cachedTooltip = tooltip.stream().map(c -> splitTooltip(minecraft, c)).flatMap(Collection::stream).toList();
			this.splitWithLanguage = language;
		}

		return this.cachedTooltip;
	}
}
