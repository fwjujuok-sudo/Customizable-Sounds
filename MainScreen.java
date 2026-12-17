package dev.soundmixer.gui;

import java.util.ArrayList;
import java.util.List;

import dev.soundmixer.SoundGroup;
import dev.soundmixer.config.MixerConfig;
import dev.soundmixer.config.VolumeRule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class MainScreen extends Screen {
	private static final SoundGroup[] GROUPS = SoundGroup.values();

	private final Screen parent;
	private int page = 0;
	private int rows = 7;
	private int navY;
	private boolean confirmReset = false;

	private BindableSlider masterSlider;
	private ButtonWidget masterMute;
	private final List<BindableSlider> sliders = new ArrayList<>();
	private final List<ButtonWidget> muteButtons = new ArrayList<>();
	private final List<VolumeRule> rowRules = new ArrayList<>();
	private ButtonWidget prevButton;
	private ButtonWidget nextButton;
	private ButtonWidget resetButton;

	public MainScreen(Screen parent) {
		super(Text.literal("Customizable Sounds"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		MixerConfig cfg = MixerConfig.get();
		int w = 260;
		int sliderW = 196;
		int btnW = 60;
		int gap = 4;
		int x = this.width / 2 - w / 2;

		sliders.clear();
		muteButtons.clear();
		rowRules.clear();
		confirmReset = false;

		// Master row: affects every sound
		masterSlider = new BindableSlider(x, 32, sliderW, 20, this::refreshButtons);
		masterMute = ButtonWidget.builder(Text.empty(), b -> {
			cfg.master.muted = !cfg.master.muted;
			masterSlider.refresh();
			refreshButtons();
		}).dimensions(x + sliderW + gap, 32, btnW, 20).build();
		addDrawableChild(masterSlider);
		addDrawableChild(masterMute);
		masterSlider.bind("All Sounds", cfg.master);

		// One row per sound type (paged)
		rows = Math.max(3, Math.min(8, (this.height - 128) / 22));
		int top = 60;
		for (int i = 0; i < rows; i++) {
			final int index = i;
			BindableSlider slider = new BindableSlider(x, top + i * 22, sliderW, 20, this::refreshButtons);
			ButtonWidget mute = ButtonWidget.builder(Text.empty(), b -> {
				VolumeRule r = rowRules.get(index);
				if (r == null) {
					return;
				}
				r.muted = !r.muted;
				sliders.get(index).refresh();
				refreshButtons();
			}).dimensions(x + sliderW + gap, top + i * 22, btnW, 20).build();
			sliders.add(slider);
			muteButtons.add(mute);
			rowRules.add(null);
			addDrawableChild(slider);
			addDrawableChild(mute);
		}

		navY = top + rows * 22 + 4;
		prevButton = ButtonWidget.builder(Text.literal("< Prev"), b -> {
			page--;
			bindPage();
		}).dimensions(x, navY, 80, 20).build();
		nextButton = ButtonWidget.builder(Text.literal("Next >"), b -> {
			page++;
			bindPage();
		}).dimensions(x + w - 80, navY, 80, 20).build();
		addDrawableChild(prevButton);
		addDrawableChild(nextButton);

		int y2 = navY + 24;
		addDrawableChild(ButtonWidget.builder(Text.literal("Individual Sounds..."),
				b -> this.client.setScreen(new SoundListScreen(this)))
				.dimensions(x, y2, 130, 20).build());
		resetButton = ButtonWidget.builder(Text.literal("Reset All"), b -> {
			if (!confirmReset) {
				confirmReset = true;
				b.setMessage(Text.literal("Sure?").formatted(Formatting.RED));
				return;
			}
			cfg.resetAll();
			confirmReset = false;
			b.setMessage(Text.literal("Reset All"));
			masterSlider.bind("All Sounds", cfg.master);
			bindPage();
		}).dimensions(x + 134, y2, 60, 20).build();
		addDrawableChild(resetButton);
		addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
				.dimensions(x + 198, y2, 62, 20).build());

		bindPage();
	}

	/** Points the visible rows at the groups for the current page. */
	private void bindPage() {
		MixerConfig cfg = MixerConfig.get();
		int maxPage = Math.max(0, (GROUPS.length - 1) / rows);
		page = Math.max(0, Math.min(page, maxPage));

		for (int i = 0; i < rows; i++) {
			int idx = page * rows + i;
			BindableSlider slider = sliders.get(i);
			ButtonWidget mute = muteButtons.get(i);
			if (idx < GROUPS.length) {
				SoundGroup g = GROUPS[idx];
				VolumeRule r = cfg.groupRule(g.key);
				rowRules.set(i, r);
				slider.bind(g.label, r);
				slider.visible = true;
				mute.visible = true;
			} else {
				rowRules.set(i, null);
				slider.visible = false;
				mute.visible = false;
			}
		}
		prevButton.active = page > 0;
		nextButton.active = page < maxPage;
		refreshButtons();
	}

	private void refreshButtons() {
		masterMute.setMessage(muteLabel(MixerConfig.get().master));
		for (int i = 0; i < rows; i++) {
			VolumeRule r = rowRules.get(i);
			if (r != null) {
				muteButtons.get(i).setMessage(muteLabel(r));
			}
		}
	}

	private static Text muteLabel(VolumeRule r) {
		return r.muted ? Text.literal("Muted").formatted(Formatting.RED) : Text.literal("Mute");
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 8, 0xFFFFFFFF);
		context.drawCenteredTextWithShadow(this.textRenderer,
				Text.literal("Drag a slider or press Mute. Changes apply instantly.").formatted(Formatting.GRAY),
				this.width / 2, 19, 0xFFAAAAAA);
		int maxPage = Math.max(0, (GROUPS.length - 1) / rows) + 1;
		context.drawCenteredTextWithShadow(this.textRenderer,
				Text.literal("Page " + (page + 1) + "/" + maxPage),
				this.width / 2, navY + 6, 0xFFAAAAAA);
	}

	@Override
	public void close() {
		MixerConfig.save();
		this.client.setScreen(parent);
	}
}
