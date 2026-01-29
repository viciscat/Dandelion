package net.azureaaron.dandelion.impl.vanilla;

import net.azureaaron.dandelion.api.ButtonOption;
import net.azureaaron.dandelion.api.LabelOption;
import net.azureaaron.dandelion.api.Option;
import net.azureaaron.dandelion.api.OptionListener;
import net.azureaaron.dandelion.api.controllers.BooleanController;
import net.azureaaron.dandelion.api.controllers.Controller;
import net.azureaaron.dandelion.api.controllers.EnumController;
import net.azureaaron.dandelion.api.controllers.FloatController;
import net.azureaaron.dandelion.api.controllers.IntegerController;
import net.azureaaron.dandelion.api.controllers.NumberController;
import net.azureaaron.dandelion.api.controllers.StringController;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class VanillaOptionAdapter {
	public static <T> VanillaOption createOption(Screen screen, Option<T> option) {
		Predicate<String> searchPredicate = getSearchPredicate(option);
		switch (option) {
			case ButtonOption buttonOption -> {
				return new VanillaOption(Button.builder(
						buttonOption.name(),
						b -> buttonOption.action().accept(screen))
					.tooltip(new DandelionTooltip(Util.<List<Component>>make(new ArrayList<>(), t -> {
						if (!buttonOption.prompt().getString().isEmpty()) {
							t.add(buttonOption.prompt());
							if (!option.description().isEmpty()) t.add(CommonComponents.EMPTY);
						}
						t.addAll(option.description());
					}))).build(), searchPredicate);
			}
			case LabelOption labelOption -> {
				return new VanillaOption(new MultiLineTextWidget(labelOption.label(), screen.getFont()).setMaxWidth(300), s -> labelOption.label().getString().toLowerCase(Locale.getDefault()).contains(s));
			}
			default -> {
			}
		}
		Controller<T> controller = option.controller();
		return controller.controllerVanilla(screen, option);
	}

	@SuppressWarnings("unchecked")
	public static <T> VanillaOption createControlledOption(Screen screen, Option<T> option, Controller<T> controller) {
		DandelionTooltip tooltip = new DandelionTooltip(option.description());
		Predicate<String> searchPredicate = getSearchPredicate(option);
		return new VanillaOption(switch (controller) {
			case BooleanController booleanController -> {

				Component on = (switch (booleanController.style()) {
					case ON_OFF -> CommonComponents.OPTION_ON;
					case YES_NO -> CommonComponents.GUI_YES;
					case TRUE_FALSE -> Component.literal("True");
				}).copy().withStyle(ChatFormatting.GREEN);
				Component off = (switch (booleanController.style()) {
					case ON_OFF -> CommonComponents.OPTION_OFF;
					case YES_NO -> CommonComponents.GUI_NO;
					case TRUE_FALSE -> Component.literal("False");
				}).copy().withStyle(ChatFormatting.RED);
				Option<Boolean> booleanOption = (Option<Boolean>) option;
				CycleButton<Boolean> button = CycleButton.booleanBuilder(on, off, booleanOption.binding().get())
					.withTooltip(ignored -> tooltip)
					.create(option.name(), (cb, b) -> {
						booleanOption.binding().set(b);
						callListeners(option);
					});
				button.active = option.modifiable();
				yield button;
			}
			case EnumController<?> enumController -> {
				Option<Enum<?>> enumOption = (Option<Enum<?>>) option;
				Function<Enum<?>, Component> formatter = (Function<Enum<?>, Component>) enumController.formatter();
				CycleButton<Enum<?>> button = CycleButton.<Enum<?>>builder(e -> formatter.apply(e).copy().withStyle(ChatFormatting.YELLOW), enumOption.binding().get())
					.withTooltip(o -> tooltip)
					.withValues(enumOption.type().getEnumConstants())
					.create(option.name(), (cb, b) -> {
						enumOption.binding().set(b);
						callListeners(option);
					});
				button.active = option.modifiable();
				yield button;
			}
			case NumberController<?> numberController -> switch (numberController) {
				case IntegerController integerController -> {
					Option<Integer> numberOption = (Option<Integer>) option;
					yield numberController.slider() ? SpacerElement.width(0) : CommonLayouts.labeledElement(screen.getFont(),
						new NumberEditBox(screen.getFont(), numberOption.binding().get(), integerController.min(), integerController.max(), integerController.step(), d -> {
							numberOption.binding().set((int) Math.round(d));
							callListeners(option);
						}), option.name());
				}
				case FloatController floatController -> {
					Option<Float> numberOption = (Option<Float>) option;
					yield numberController.slider() ? SpacerElement.width(0) : CommonLayouts.labeledElement(screen.getFont(),
						new NumberEditBox(screen.getFont(), numberOption.binding().get(), floatController.min(), floatController.max(), floatController.step(), d -> {
							numberOption.binding().set((float) d);
							callListeners(option);
						}), option.name());
				}
			};
			case StringController stringController -> {
				Option<String> stringOption = (Option<String>) option;
				yield CommonLayouts.labeledElement(screen.getFont(),
					Util.make(new EditBox(screen.getFont(), 150, 20, stringOption.name()), editBox -> {
						editBox.setValue(stringOption.binding().get());
						editBox.setTooltip(tooltip);
						editBox.setResponder(s -> {
							stringOption.binding().set(s);
							callListeners(option);
						});
					}), stringOption.name()
				);
			}
			default -> {
				Button build = Button.builder(Component.literal("Missing widget for" + controller.getClass()), b -> {
				}).build();
				build.active = false;
				yield build;
			}
		}, searchPredicate);
	}

	private static <T> void callListeners(Option<T> option) {
		for (OptionListener<T> listener : option.listeners()) {
			listener.onUpdate(option, OptionListener.UpdateType.VALUE_CHANGE);
		}
	}

	private static Predicate<String> getSearchPredicate(Option<?> option) {
		return s -> option.modifiable() && (
			option.name().getString().toLowerCase(Locale.getDefault()).equals(s) ||
				Stream.concat(option.description().stream(), option.tags().stream()).map(Component::getString).anyMatch(desc -> desc.toLowerCase(Locale.getDefault()).contains(s))
		);
	}
}
