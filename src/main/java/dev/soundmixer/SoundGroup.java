package dev.soundmixer;

import java.util.function.BiPredicate;

import net.minecraft.sound.SoundCategory;

/**
 * The "major sound types" shown in the menu. A sound belongs to the FIRST group that matches,
 * so the order here matters (specific groups come before broad ones).
 */
public enum SoundGroup {
	MINING("mining", "Mining (block hit)",
			(p, c) -> p.startsWith("block.") && p.endsWith(".hit")),
	BREAKING("break", "Block breaking",
			(p, c) -> p.startsWith("block.") && p.endsWith(".break")),
	PLACING("place", "Block placing",
			(p, c) -> p.startsWith("block.") && p.endsWith(".place")),
	EXPLOSIONS("explosions", "Explosions & fireworks",
			(p, c) -> p.equals("entity.generic.explode") || p.startsWith("entity.tnt.")
					|| p.startsWith("entity.firework_rocket.")),
	EAT_DRINK("eat_drink", "Eating & drinking",
			(p, c) -> p.startsWith("entity.generic.eat") || p.startsWith("entity.generic.drink")
					|| p.equals("entity.player.burp")),
	PLAYER_ATTACK("player_attack", "Player attacks",
			(p, c) -> p.startsWith("entity.player.attack")),
	PLAYER_HURT("player_hurt", "Player damage & death",
			(p, c) -> p.startsWith("entity.player.hurt") || p.startsWith("entity.player.death")),
	PROJECTILES("projectiles", "Bows & projectiles",
			(p, c) -> p.startsWith("entity.arrow.") || p.startsWith("item.crossbow.")
					|| p.startsWith("item.trident.") || p.startsWith("entity.snowball.")
					|| p.startsWith("entity.egg.") || p.startsWith("entity.ender_pearl.")
					|| p.startsWith("entity.splash_potion.") || p.startsWith("entity.lingering_potion.")
					|| p.startsWith("entity.experience_bottle.") || p.startsWith("entity.wind_charge.")
					|| p.startsWith("entity.fishing_bobber.")),
	FALL_ELYTRA("fall_elytra", "Falling & elytra",
			(p, c) -> p.contains(".small_fall") || p.contains(".big_fall") || p.startsWith("item.elytra.")),
	WATER("water", "Swimming & splashing",
			(p, c) -> p.endsWith(".swim") || p.contains(".splash")),
	ITEM_PICKUP("pickup", "Item & XP pickup",
			(p, c) -> p.equals("entity.item.pickup") || p.equals("entity.experience_orb.pickup")),
	ARMOR("armor", "Armor equipping",
			(p, c) -> p.startsWith("item.armor.")),
	FIRE_LAVA("fire_lava", "Fire & lava",
			(p, c) -> p.startsWith("block.fire.") || p.startsWith("block.lava.")),
	DOORS("doors", "Doors, chests & buttons",
			(p, c) -> p.startsWith("block.") && (p.contains("door") || p.contains("chest")
					|| p.contains("barrel") || p.contains("shulker_box") || p.contains("fence_gate")
					|| p.contains("button") || p.contains("lever") || p.contains("pressure_plate"))),
	FOOTSTEPS("footsteps", "Footsteps (players & mobs)",
			(p, c) -> p.endsWith(".step")),
	PLAYER_OTHER("player_other", "Other player sounds",
			(p, c) -> p.startsWith("entity.player.")),
	WEATHER("weather", "Weather & thunder",
			(p, c) -> p.startsWith("weather.") || p.startsWith("entity.lightning_bolt.")),
	AMBIENT("ambient", "Ambient & cave sounds",
			(p, c) -> p.startsWith("ambient.")),
	HOSTILE("hostile", "Hostile mobs",
			(p, c) -> c == SoundCategory.HOSTILE),
	PASSIVE("passive", "Passive & neutral mobs",
			(p, c) -> c == SoundCategory.NEUTRAL);

	public final String key;
	public final String label;
	private final BiPredicate<String, SoundCategory> matcher;

	SoundGroup(String key, String label, BiPredicate<String, SoundCategory> matcher) {
		this.key = key;
		this.label = label;
		this.matcher = matcher;
	}

	/** @return the first group that matches this sound path/category, or null for none. */
	public static SoundGroup match(String path, SoundCategory category) {
		for (SoundGroup g : values()) {
			if (g.matcher.test(path, category)) {
				return g;
			}
		}
		return null;
	}
}
