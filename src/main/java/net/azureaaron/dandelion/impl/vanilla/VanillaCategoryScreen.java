package net.azureaaron.dandelion.impl.vanilla;

import net.azureaaron.dandelion.api.ConfigCategory;
import net.azureaaron.dandelion.api.Option;
import net.azureaaron.dandelion.api.OptionGroup;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.stream.Stream;

class VanillaCategoryScreen extends VanillaBaseScreen {

	private final ConfigCategory category;
	private final GridLayout contentLayout = new GridLayout().columnSpacing(8).rowSpacing(4);

	VanillaCategoryScreen(ConfigCategory category, Screen parent) {
		super(category.name(), parent);
		this.category = category;
		contentLayout.defaultCellSetting().alignVerticallyBottom();
	}

	@Override
	protected void init() {
		super.init();
		GridLayout.RowHelper content = contentLayout.createRowHelper(2);
		OptionGroup rootGroup = category.rootGroup();
		if (rootGroup != null) {
			for (Option<?> option : rootGroup.options()) {
				VanillaOption vanillaOption = getOption(option);
				options.add(vanillaOption);
				content.addChild(vanillaOption.widget());
			}
			content.addChild(SpacerElement.height(20), 2);
		}
		for (OptionGroup group : category.groups()) {
			Button build = Button.builder(group.name(), b -> minecraft.setScreen(new VanillaGroupScreen(group, this)))
				.tooltip(new DandelionTooltip(group.description()))
				.build();
			options.add(new VanillaOption(build, s -> group.name().getString().toLowerCase(Locale.getDefault()).equals(s) ||
				Stream.concat(group.description().stream(), group.tags().stream()).map(Component::getString).anyMatch(desc -> desc.toLowerCase(Locale.getDefault()).contains(s))));
			content.addChild(build);
		}
		finishLayout(contentLayout);
	}
}
