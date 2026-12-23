package com.yamamistaketracker;

import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.SpotanimID;

/**
 * Confirmed Yama ids from RuneLite gameval constants.
 * Unconfirmed mappings are omitted on purpose.
 */
final class YamaIds
{
	static final int YAMA = NpcID.YAMA;
	static final int VOID_FLARE = NpcID.YAMA_VOIDFLARE;
	static final int METEOR_NPC = NpcID.YAMA_METEOR_NPC;

	static final int MELEE_ANIMATION = AnimationID.NPC_YAMA01_MELEE01;
	static final int STOMP_ANIMATION = AnimationID.NPC_YAMA01_STOMP01;
	static final int VOID_FLARE_EXPLODE_ANIMATION = AnimationID.NPC_VOIDFLARE_EXPLODE;

	static final int PLAYER_FIRE_IMPACT = SpotanimID.VFX_PLAYER_YAMA_MAGIC_FIRE_IMPACT01;
	static final int PLAYER_FIRE_IMPACT_END = SpotanimID.VFX_PLAYER_YAMA_MAGIC_FIRE_IMPACT_END;

	static final int PLAYER_SHADOW_IMPACT = SpotanimID.VFX_PLAYER_YAMA_MAGIC_SHADOW_IMPACT01;
	static final int PLAYER_SHADOW_IMPACT_END = SpotanimID.VFX_PLAYER_YAMA_MAGIC_SHADOW_IMPACT_END;
	static final int PLAYER_SHADOW_IMPACT_START = SpotanimID.VFX_PLAYER_YAMA_MAGIC_SHADOW_IMPACT_START;

	static final int FIRE_IMMUNITY = SpotanimID.VFX_YAMA_FIRE_IMMUNITY;
	static final int SHADOW_IMMUNITY = SpotanimID.VFX_YAMA_SHADOW_IMMUNITY;

	static final int VOID_FLARE_HUMAN_IMPACT_RED = SpotanimID.VFX_VOIDFLARE_HUMAN_IMPACT_RED;
	static final int VOID_FLARE_HUMAN_IMPACT_BLUE = SpotanimID.VFX_VOIDFLARE_HUMAN_IMPACT_BLUE;

	/** Projectile.getId() returns these spotanim ids. */
	static final int FIRE_SKULL_PROJECTILE = SpotanimID.VFX_PROJ_YAMA_FIRE_SKULL_01;
	static final int FLAMING_ROCK_PROJECTILE = SpotanimID.VFX_YAMA_FLAMING_ROCK_PROJECTILE_01;
	static final int METEOR_PROJECTILE_1 = SpotanimID.VFX_YAMA_METEOR_PROJECTILE_01;
	static final int METEOR_PROJECTILE_2 = SpotanimID.VFX_YAMA_METEOR_PROJECTILE_02;
	static final int METEOR_PROJECTILE_3 = SpotanimID.VFX_YAMA_METEOR_PROJECTILE_03;

	static final int SHADOW_SPIKE_PROJECTILE = SpotanimID.VFX_YAMA_SHADOW_SPIKE_PROJECTILE_01;
	static final int SHADOW_ROOT_PROJECTILE = SpotanimID.VFX_YAMA_SHADOW_ROOT_PROJECTILE_01;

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
