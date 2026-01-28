package net.azureaaron.dandelion.impl.vanilla;

import net.azureaaron.dandelion.api.Option;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import java.util.ArrayList;
import java.util.List;

class VanillaBaseScreen extends Screen {
	private static final Identifier MENU_LIST_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/menu_list_background.png");
	private static final Identifier INWORLD_MENU_LIST_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");

	protected final Screen parent;
	protected ScrollableLayout contentScrollLayout = new ScrollableLayout(minecraft, new FrameLayout(), 0); // Placeholder to not have it null
	protected final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
	protected final List<VanillaOption> options = new ArrayList<>();

	protected VanillaBaseScreen(Component title, Screen parent) {
		super(title);
		this.parent = parent;
	}

	@Override
	protected void init() {
		layout.addTitleHeader(title, font);
		layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, b -> onClose()).build());
	}

	protected void finishLayout(Layout content) {
		contentScrollLayout = new ScrollableLayout(minecraft, content, 130);
		layout.addToContents(contentScrollLayout);
		layout.visitWidgets(this::addRenderableWidget);
		repositionElements();
	}


	@Override
	protected void repositionElements() {
		contentScrollLayout.setMaxHeight(layout.getContentHeight());
		layout.arrangeElements();
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int i, int j, float f) {
		super.renderBackground(graphics, i, j, f);
		Identifier identifier = this.minecraft.level == null ? MENU_LIST_BACKGROUND : INWORLD_MENU_LIST_BACKGROUND;
		graphics.blit(
			RenderPipelines.GUI_TEXTURED,
			identifier,
			0,
			layout.getHeaderHeight(),
			width,
			height - layout.getFooterHeight(),
			width,
			layout.getContentHeight(),
			32,
			32,
			ARGB.white(0.5f)
		);
		Identifier headerSeparator = this.minecraft.level == null ? Screen.HEADER_SEPARATOR : Screen.INWORLD_HEADER_SEPARATOR;
		Identifier footerSeparator = this.minecraft.level == null ? Screen.FOOTER_SEPARATOR : Screen.INWORLD_FOOTER_SEPARATOR;
		graphics.blit(RenderPipelines.GUI_TEXTURED, headerSeparator, 0, layout.getHeaderHeight() - 2, 0.0F, 0.0F, width, 2, 32, 2);
		graphics.blit(RenderPipelines.GUI_TEXTURED, footerSeparator, 0, height - layout.getFooterHeight(), 0.0F, 0.0F, width, 2, 32, 2);
	}

	protected <T> VanillaOption getOption(Option<T> option) {
		return VanillaOptionAdapter.createOption(this, option);
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}
}
