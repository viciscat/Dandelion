package net.azureaaron.dandelion.impl.vanilla;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;

import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.OptionalDouble;
import java.util.function.DoubleConsumer;

public class NumberEditBox extends EditBox {
	private static final NumberFormat NUMBER_FORMAT = NumberFormat.getNumberInstance();
	private static final DecimalFormatSymbols DECIMAL_FORMAT_SYMBOLS = DecimalFormatSymbols.getInstance();

	private final double min;
	private final double max;
	private final double step;
	private final DoubleConsumer listener;

	private double lastValidValue;

	public NumberEditBox(Font font, Number initialValue, double min, double max, double step, DoubleConsumer listener) {
		super(font, 150, 20, CommonComponents.EMPTY);
		this.min = min;
		this.max = max;
		this.step = step;
		this.listener = listener;
		super.setResponder(this::onChanged);
		setValue(initialValue);
	}

	private double roundToNearestStep(double value) {
		return step <= 0 ? value : (Math.round(value / step) * step);
	}

	public void setValue(Number value) {
		setValue(NUMBER_FORMAT.format(roundToNearestStep(value.doubleValue())));
	}

	private void onChanged(String s) {
		OptionalDouble tried = tryParseDouble(s);
		if (tried.isPresent()) lastValidValue = tried.getAsDouble();
	}

	private OptionalDouble tryParseDouble(String s) {
		s = s.replace(DECIMAL_FORMAT_SYMBOLS.getGroupingSeparator(), ' ');
		ParsePosition parsePosition = new ParsePosition(0);
		Number number = NUMBER_FORMAT.parse(s, parsePosition);
		if (number == null || parsePosition.getIndex() != s.length()) return OptionalDouble.empty();
		double value = roundToNearestStep(number.doubleValue());
		if (value < min || value > max) return OptionalDouble.empty();
		return OptionalDouble.of(value);
	}

	@Override
	public void setFocused(boolean focused) {
		super.setFocused(focused);
		if (!focused) setValue(NUMBER_FORMAT.format(lastValidValue));
		listener.accept(lastValidValue);
	}
}
