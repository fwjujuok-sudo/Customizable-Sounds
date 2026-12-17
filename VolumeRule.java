package dev.soundmixer.config;

/** A volume level plus a mute switch. Muting keeps the slider value so unmuting restores it. */
public class VolumeRule {
	public boolean muted = false;
	public float volume = 1.0f;

	public float effective() {
		return muted ? 0.0f : Math.max(0.0f, Math.min(1.0f, volume));
	}

	public boolean isDefault() {
		return !muted && volume >= 0.999f;
	}
}
