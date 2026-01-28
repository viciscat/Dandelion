package net.azureaaron.dandelion.impl.vanilla;

import net.azureaaron.dandelion.api.ConfigCategory;
import net.azureaaron.dandelion.api.ConfigManager;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class VanillaCategoriesScreen extends VanillaBaseScreen {
	private final ConfigManager<?> manager;
	private final List<ConfigCategory> categories;
	private final GridLayout contentLayout = new GridLayout().columnSpacing(8).rowSpacing(4);


	public VanillaCategoriesScreen(ConfigManager<?> manager, Component title, List<ConfigCategory> categories, Screen parent) {
		super(title, parent);
		this.manager = manager;
		this.categories = categories;
	}

	@Override
	protected void init() {
		super.init();
		GridLayout.RowHelper content = contentLayout.createRowHelper(2);
		for (ConfigCategory category : categories) {
			content.addChild(Button.builder(category.name(), b -> minecraft.setScreen(new VanillaCategoryScreen(category, this))).tooltip(Tooltip.create(category.description())).build());
		}
		finishLayout(contentLayout);
	}

	@Override
	public void onClose() {
		manager.save();
		super.onClose();
	}
}
