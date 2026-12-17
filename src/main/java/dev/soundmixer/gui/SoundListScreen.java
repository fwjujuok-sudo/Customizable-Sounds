package dev.soundmixer.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import dev.soundmixer.config.MixerConfig;
import dev.soundmixer.config.VolumeRule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.registry.Registries;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** Searchable, paged list of every sound in the game. Click one to set its own volume. */
public class SoundListScreen extends Screen {
	private static List<String> allSounds;

	private final Screen parent;
	private List<String> filtered = List.of();
	private String query = "";
	private boolean changedOnly = false;
	private int page = 0;
	private int rows = 8;
	private int navY;

	private TextFieldWidget search;
	private ButtonWidget changedButton;
	private final List<ButtonWidget> rowButtons = new ArrayList<>();
	private ButtonWidget prevButton;
	private ButtonWidget nextButton;

	public SoundListScreen(Screen parent) {
		super(Text.literal("Individual Sounds"));
		this.parent = parent;
	}

	private static List<String> allSounds() {
		if (allSounds == null) {
			allSounds = Registries.SOUND_EVENT.getIds().stream()
					.map(Identifier::toString)
					.sorted()
					.collect(Collectors.toList());
		}
		return allSounds;
	}

	@Override
	protected void init() {
		int w = 260;
		int x = this.width / 2 - w / 2;

		search = new TextFieldWidget(this.textRenderer, x, 34, 170, 20, Text.literal("Search"));
		search.setPlaceholder(Text.literal("Search... (pickaxe, step, zombie)"));
		search.setMaxLength(64);
		search.setText(query);
		search.setChangedListener(s -> {
			query = s;
			page = 0;
			refilter();
		});
		addDrawableChild(search);
		setInitialFocus(search);

		changedButton = ButtonWidget.builder(changedLabel(), b -> {
			changedOnly = !changedOnly;
			b.setMessage(changedLabel());
			page = 0;
			refilter();
		}).dimensions(x + 174, 34, 86, 20).build();
		addDrawableChild(changedButton);

		rows = Math.max(3, Math.min(10, (this.height - 128) / 22));
		rowButtons.clear();
		int top = 60;
		for (int i = 0; i < rows; i++) {
			final int index = i;
			ButtonWidget b = ButtonWidget.builder(Text.empty(), btn -> open(index))
					.dimensions(x, top + i * 22, w, 20).build();
			rowButtons.add(b);
			addDrawableChild(b);
		}

		navY = top + rows * 22 + 4;
		prevButton = ButtonWidget.builder(Text.literal("< Prev"), b -> {
			page--;
			refreshRows();
		}).dimensions(x, navY, 80, 20).build();
		nextButton = ButtonWidget.builder(Text.literal("Next >"), b -> {
			page++;
			refreshRows();
		}).dimensions(x + w - 80, navY, 80, 20).build();
		addDrawableChild(prevButton);
		addDrawableChild(nextButton);
		addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
				.dimensions(x + 86, navY, w - 172, 20).build());

		refilter();
	}

	private Text changedLabel() {
		return Text.literal("Changed: ").append(changedOnly
				? Text.literal("ON").formatted(Formatting.GREEN)
				: Text.literal("OFF").formatted(Formatting.GRAY));
	}

	private void refilter() {
		String q = query.toLowerCase(Locale.ROOT).trim();
		MixerConfig cfg = MixerConfig.get();
		filtered = allSounds().stream()
				.filter(s -> q.isEmpty() || s.contains(q))
				.filter(s -> {
					if (!changedOnly) {
						return true;
					}
					VolumeRule r = cfg.sounds.get(s);
					return r != null && !r.isDefault();
				})
				.collect(Collectors.toList());
		refreshRows();
	}

	private void refreshRows() {
		MixerConfig cfg = MixerConfig.get();
		int maxPage = Math.max(0, (filtered.size() - 1) / rows);
		page = Math.max(0, Math.min(page, maxPage));

		for (int i = 0; i < rowButtons.size(); i++) {
			ButtonWidget b = rowButtons.get(i);
			int idx = page * rows + i;
			if (idx < filtered.size()) {
				String id = filtered.get(idx);
				String shown = id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id;
				MutableText label = Text.literal(shown);
				VolumeRule r = cfg.sounds.get(id);
				if (r != null && !r.isDefault()) {
					label.append(r.muted
							? Text.literal("  [MUTED]").formatted(Formatting.RED)
							: Text.literal("  [" + Math.round(r.volume * 100) + "%]").formatted(Formatting.YELLOW));
				}
				b.setMessage(label);
				b.visible = true;
			} else {
				b.visible = false;
			}
		}
		prevButton.active = page > 0;
		nextButton.active = page < maxPage;
	}

	private void open(int rowIndex) {
		int idx = page * rows + rowIndex;
		if (idx < filtered.size()) {
			this.client.setScreen(new SoundRuleScreen(this, filtered.get(idx)));
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 10, 0xFFFFFFFF);
		context.drawCenteredTextWithShadow(this.textRenderer,
				Text.literal("A sound's own setting overrides its sound type").formatted(Formatting.GRAY),
				this.width / 2, 21, 0xFFAAAAAA);
		int maxPage = Math.max(0, (filtered.size() - 1) / rows) + 1;
		context.drawCenteredTextWithShadow(this.textRenderer,
				Text.literal("Page " + (page + 1) + "/" + maxPage + "  -  " + filtered.size() + " sounds"),
				this.width / 2, navY + 26, 0xFFAAAAAA);
	}

	@Override
	public void close() {
		MixerConfig.save();
		this.client.setScreen(parent);
	}
}
