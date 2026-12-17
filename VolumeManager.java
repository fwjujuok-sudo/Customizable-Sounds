package dev.soundmixer;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import dev.soundmixer.config.MixerConfig;
import dev.soundmixer.config.VolumeRule;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

/**
 * Works out the multiplier for a sound:
 * master x (the sound's own rule if it has one, otherwise its group's rule).
 */
public final class VolumeManager {
	private record Key(Identifier id, SoundCategory category) {
	}

	private static final Map<Key, Optional<SoundGroup>> GROUP_CACHE = new ConcurrentHashMap<>();

	private VolumeManager() {
	}

	public static float multiplier(SoundInstance sound) {
		MixerConfig cfg = MixerConfig.get();
		float m = cfg.master.effective();

		Identifier id = sound.getId();
		if (id == null) {
			return m;
		}

		if (!cfg.sounds.isEmpty()) {
			VolumeRule individual = cfg.sounds.get(id.toString());
			if (individual != null) {
				return m * individual.effective();
			}
		}

		SoundGroup group = GROUP_CACHE
				.computeIfAbsent(new Key(id, sound.getCategory()),
						k -> Optional.ofNullable(SoundGroup.match(k.id().getPath(), k.category())))
				.orElse(null);
		if (group != null) {
			VolumeRule r = cfg.groups.get(group.key);
			if (r != null) {
				m *= r.effective();
			}
		}
		return m;
	}
}
