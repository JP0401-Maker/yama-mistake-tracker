package com.yamamistaketracker;

/**
 * Confirmed Yama ids from the OSRS wiki cache dump and RuneLite gameval.
 * Unconfirmed mappings are omitted on purpose.
 */
final class YamaIds
{
	/** Combat Yama, phases 1-3. Wiki monster id and RuneLite {@code NpcID.YAMA}. */
	static final int YAMA = 14176;

	/** Void Flare. Wiki lists both fire and shadow flares as 14179. */
	static final int VOID_FLARE = 14179;

	/** Meteor Strike npc. RuneLite {@code NpcID.YAMA_METEOR_NPC}. */
	static final int METEOR_NPC = 14182;

	/** Yama melee swing. RuneLite {@code AnimationID.NPC_YAMA01_MELEE01}. */
	static final int MELEE_ANIMATION = 12146;

	/** Shadow Stomp. RuneLite {@code AnimationID.NPC_YAMA01_STOMP01}. Wiki names the phase 2 shadow special Shadow Stomp. */
	static final int STOMP_ANIMATION = 12148;

	/** Void flare explode animation. RuneLite {@code AnimationID.NPC_VOIDFLARE_EXPLODE}. */
	static final int VOID_FLARE_EXPLODE_ANIMATION = 12136;

	/** Player magic fire impact. Spotanim 3247. */
	static final int PLAYER_FIRE_IMPACT = 3247;
	static final int PLAYER_FIRE_IMPACT_END = 3248;

	/** Player magic shadow impact. Spotanims 3244, 3245, and later start graphic 4023. */
	static final int PLAYER_SHADOW_IMPACT = 3244;
	static final int PLAYER_SHADOW_IMPACT_END = 3245;
	static final int PLAYER_SHADOW_IMPACT_START = 4023;

	/** Fire immunity graphic. Spotanim 3280, {@code vfx_yama_fire_immunity}. */
	static final int FIRE_IMMUNITY = 3280;

	/** Shadow immunity graphic. Spotanim 3281, {@code vfx_yama_shadow_immunity}. */
	static final int SHADOW_IMMUNITY = 3281;

	/** Void flare human impact graphics. Red 3241, blue 3242. Colour-to-element is not confirmed. */
	static final int VOID_FLARE_HUMAN_IMPACT_RED = 3241;
	static final int VOID_FLARE_HUMAN_IMPACT_BLUE = 3242;

	/** Fire-named projectiles. Spotanim ids, which {@code Projectile.getId()} returns. */
	static final int FIRE_SKULL_PROJECTILE = 3250;
	static final int FLAMING_ROCK_PROJECTILE = 3254;
	static final int METEOR_PROJECTILE_1 = 3271;
	static final int METEOR_PROJECTILE_2 = 3272;
	static final int METEOR_PROJECTILE_3 = 3273;

	/** Shadow-named projectiles. */
	static final int SHADOW_SPIKE_PROJECTILE = 3257;
	static final int SHADOW_ROOT_PROJECTILE = 3260;

	private YamaIds()
	{
	}

	static boolean isFireImpact(int spotanim)
	{
		return spotanim == PLAYER_FIRE_IMPACT || spotanim == PLAYER_FIRE_IMPACT_END;
	}

	static boolean isShadowImpact(int spotanim)
	{
		return spotanim == PLAYER_SHADOW_IMPACT
			|| spotanim == PLAYER_SHADOW_IMPACT_END
			|| spotanim == PLAYER_SHADOW_IMPACT_START;
	}

	static boolean isVoidFlareHumanImpact(int spotanim)
	{
		return spotanim == VOID_FLARE_HUMAN_IMPACT_RED || spotanim == VOID_FLARE_HUMAN_IMPACT_BLUE;
	}

	static boolean isFireSpecialProjectile(int id)
	{
		return id == FIRE_SKULL_PROJECTILE
			|| id == FLAMING_ROCK_PROJECTILE
			|| id == METEOR_PROJECTILE_1
			|| id == METEOR_PROJECTILE_2
			|| id == METEOR_PROJECTILE_3;
	}

	static boolean isShadowSpecialProjectile(int id)
	{
		return id == SHADOW_SPIKE_PROJECTILE || id == SHADOW_ROOT_PROJECTILE;
	}
}
