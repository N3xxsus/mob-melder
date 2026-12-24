package de.huehnerreitermelder;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

/** Einfacher Schieberegler mit Werten von 0 bis 1. */
public class Slider extends AbstractSliderButton {
	private final DoubleFunction<String> label;
	private final DoubleConsumer onChange;

	public Slider(int x, int y, int width, double start, DoubleFunction<String> label, DoubleConsumer onChange) {
		super(x, y, width, 20, Component.literal(label.apply(start)), start);
		this.label = label;
		this.onChange = onChange;
	}

	@Override
	protected void updateMessage() {
		setMessage(Component.literal(label.apply(value)));
	}

	@Override
	protected void applyValue() {
		onChange.accept(value);
	}
}
