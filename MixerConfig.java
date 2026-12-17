package dev.soundmixer.config;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import dev.soundmixer.SoundMixerClient;
import net.fabricmc.loader.api.FabricLoader;

/** Saved to .minecraft/config/soundmixer.json. Only non-default settings are written. */
public class MixerConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static MixerConfig instance = new MixerConfig();

	/** Applies to every sound. */
	public VolumeRule master = new VolumeRule();

	/** Per sound-type settings, keyed by SoundGroup.key. */
	public Map<String, VolumeRule> groups = new LinkedHashMap<>();

	/** Per individual sound settings, keyed by full id like "minecraft:block.stone.hit". */
	public Map<String, VolumeRule> sounds = new LinkedHashMap<>();

	public static MixerConfig get() {
		return instance;
	}

	public VolumeRule groupRule(String key) {
		return groups.computeIfAbsent(key, k -> new VolumeRule());
	}

	public VolumeRule soundRule(String id) {
		return sounds.computeIfAbsent(id, k -> new VolumeRule());
	}

	public void resetAll() {
		master = new VolumeRule();
		groups.clear();
		sounds.clear();
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("soundmixer.json");
	}

	public static void load() {
		Path p = path();
		if (Files.exists(p)) {
			try (Reader reader = Files.newBufferedReader(p)) {
				MixerConfig loaded = GSON.fromJson(reader, MixerConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			} catch (Exception e) {
				SoundMixerClient.LOGGER.error("Could not read soundmixer.json, using defaults", e);
			}
		}
		instance.sanitize();
	}

	public static void save() {
		MixerConfig out = new MixerConfig();
		out.master = instance.master;
		instance.groups.forEach((k, v) -> {
			if (!v.isDefault()) {
				out.groups.put(k, v);
			}
		});
		instance.sounds.forEach((k, v) -> {
			if (!v.isDefault()) {
				out.sounds.put(k, v);
			}
		});
		try (Writer writer = Files.newBufferedWriter(path())) {
			GSON.toJson(out, writer);
		} catch (Exception e) {
			SoundMixerClient.LOGGER.error("Could not save soundmixer.json", e);
		}
	}

	private void sanitize() {
		if (master == null) master = new VolumeRule();
		if (groups == null) groups = new LinkedHashMap<>();
		if (sounds == null) sounds = new LinkedHashMap<>();
		groups.values().removeIf(r -> r == null);
		sounds.values().removeIf(r -> r == null);
		fix(master);
		groups.values().forEach(MixerConfig::fix);
		sounds.values().forEach(MixerConfig::fix);
	}

	private static void fix(VolumeRule r) {
		r.volume = Math.max(0.0f, Math.min(1.0f, r.volume));
	}
}
