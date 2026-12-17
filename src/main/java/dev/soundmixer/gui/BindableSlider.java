package dev.soundmixer.gui;

import dev.soundmixer.config.VolumeRule;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/** A 0-100% slider that can be pointed at a different VolumeRule (used when paging). */
final class BindableSlider extends SliderWidget {
	private String label;
	private VolumeRule rule;
	private final Runnable onChange;

	BindableSlider(int x, int y, int width, int height, Runnable onChange) {
		super(x, y, width, height, Text.empty(), 1.0);
		this.onChange = onChange;
	}

	void bind(String label, VolumeRule rule) {
		this.label = label;
		this.rule = rule;
		refresh();
	}

	/** Re-reads the rule (e.g. after the mute button changed it). */
	void refresh() {
		if (rule == null) {
			return;
		}
		this.value = rule.volume;
		updateMessage();
	}

	@Override
	protected void updateMessage() {
		if (label == null || rule == null) {
			return;
		}
		String state = rule.muted ? "MUTED" : Math.round(rule.volume * 100) + "%";
		setMessage(Text.literal(label + ": " + state));
	}

	@Override
	protected void applyValue() {
		if (rule == null) {
			return;
		}
		rule.volume = Math.round((float) this.value * 20.0f) / 20.0f; // steps of 5%
		rule.muted = false; // dragging the slider unmutes
		if (onChange != null) {
			onChange.run();
		}
	}
}
