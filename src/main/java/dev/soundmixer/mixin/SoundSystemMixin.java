package dev.soundmixer.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.soundmixer.VolumeManager;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;

/**
 * Every sound's final volume (when it starts, and every tick while it keeps playing)
 * comes out of SoundSystem.getAdjustedVolume(SoundInstance). We scale that result.
 * A result of 0 makes the game skip the sound entirely.
 */
@Mixin(SoundSystem.class)
public abstract class SoundSystemMixin {
	@Inject(method = "getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F",
			at = @At("RETURN"), cancellable = true)
	private void soundmixer$scaleVolume(SoundInstance sound, CallbackInfoReturnable<Float> cir) {
		try {
			cir.setReturnValue(cir.getReturnValueF() * VolumeManager.multiplier(sound));
		} catch (Throwable ignored) {
			// never let a bug here break the game's audio
		}
	}
}
