package net.azureaaron.dandelion.impl.vanilla;

import net.azureaaron.dandelion.api.Option;
import net.azureaaron.dandelion.api.OptionGroup;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.Screen;

class VanillaGroupScreen extends VanillaBaseScreen {

	private final OptionGroup group;
	private final GridLayout contentLayout = new GridLayout().columnSpacing(8).rowSpacing(4);

	VanillaGroupScreen(OptionGroup group, Screen parent) {
		super(group.name(), parent);
		this.group = group;
		contentLayout.defaultCellSetting().alignVerticallyBottom();
	}

	@Override
	protected void init() {
		super.init();
		GridLayout.RowHelper content = contentLayout.createRowHelper(2);
		for (Option<?> option : group.options()) {
			VanillaOption vanillaOption = getOption(option);
			options.add(vanillaOption);
			content.addChild(vanillaOption.widget());
		}
		finishLayout(contentLayout);
	}
}
