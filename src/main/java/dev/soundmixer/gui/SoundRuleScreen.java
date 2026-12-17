package dev.soundmixer.gui;

import dev.soundmixer.config.MixerConfig;
import dev.soundmixer.config.VolumeRule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

/** Volume / mute for one specific sound. */
public class SoundRuleScreen extends Screen {
	private final Screen parent;
	private final String soundId;
	private VolumeRule rule;
	private BindableSlider slider;
	private ButtonWidget muteButton;

	public SoundRuleScreen(Screen parent, String soundId) {
		super(Text.literal(soundId.startsWith("minecraft:") ? soundId.substring("minecraft:".length()) : soundId));
		this.parent = parent;
		this.soundId = soundId;
	}

	@Override
	protected void init() {
		rule = MixerConfig.get().soundRule(soundId);
		int w = 260;
		int x = this.width / 2 - w / 2;
		int y = Math.max(44, this.height / 2 - 60);
		int step = 24;

		slider = new BindableSlider(x, y, w, 20, this::refreshMute);
		addDrawableChild(slider);
		slider.bind("Volume", rule);
		y += step;

		muteButton = ButtonWidget.builder(Text.empty(), b -> {
			rule.muted = !rule.muted;
			slider.refresh();
			refreshMute();
		}).dimensions(x, y, w, 20).build();
		addDrawableChild(muteButton);
		refreshMute();
		y += step;

		addDrawableChild(ButtonWidget.builder(Text.literal("Play Preview"), b -> preview())
				.dimensions(x, y, w, 20).build());
		y += step;

		addDrawableChild(ButtonWidget.builder(Text.literal("Reset to Default"), b -> {
			MixerConfig.get().sounds.remove(soundId);
			close();
		}).dimensions(x, y, w, 20).build());
		y += step;

		addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
				.dimensions(x, y, w, 20).build());
	}

	private void refreshMute() {
		muteButton.setMessage(Text.literal("Muted: ")
				.append(rule.muted
						? Text.literal("YES").formatted(Formatting.RED)
						: Text.literal("NO").formatted(Formatting.GREEN)));
	}

	/** Plays the sound through the normal path, so the preview reflects your settings. */
	private void preview() {
		Identifier id = Identifier.tryParse(soundId);
		MinecraftClient mc = MinecraftClient.getInstance();
		if (id == null || mc.player == null) {
			return;
		}
		mc.getSoundManager().play(new PositionedSoundInstance(SoundEvent.of(id), SoundCategory.MASTER,
				1.0f, 1.0f, Random.create(), mc.player.getX(), mc.player.getY(), mc.player.getZ()));
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFFFFFFFF);
		context.drawCenteredTextWithShadow(this.textRenderer,
				Text.literal("Preview only plays in a world").formatted(Formatting.GRAY),
				this.width / 2, 26, 0xFFAAAAAA);
	}

	@Override
	public void close() {
		MixerConfig.save();
		this.client.setScreen(parent);
	}
}
