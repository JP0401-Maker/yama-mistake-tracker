package com.yamamistaketracker;

import java.util.Optional;

/**
 * Classifies a mistake only from evidence that already exists after the punish.
 */
final class MistakeClassifier
{
	private MistakeClassifier()
	{
	}

	static Optional<MistakeKind> classify(HitObservation observation)
	{
		if (observation == null || !observation.fightActive)
		{
			return Optional.empty();
		}

		if (observation.death)
		{
			return Optional.of(MistakeKind.DEATH);
		}

		if (observation.skippedHitsplat || observation.damage <= 0)
		{
			return Optional.empty();
		}

		if (observation.voidFlareImpactSeen)
		{
			return Optional.of(MistakeKind.VOID_FLARE_HIT);
		}

		if (observation.fireSpecialSeen && observation.shadowSpecialSeen)
		{
			return Optional.of(MistakeKind.SPECIAL_HIT);
		}

		if (observation.fireSpecialSeen)
		{
			if (!observation.fireImmunitySeen)
			{
				return Optional.of(MistakeKind.FIRE_SPECIAL_GLYPH_MISS);
			}
			return Optional.of(MistakeKind.FIRE_SPECIAL_HIT);
		}

		if (observation.shadowSpecialSeen)
		{
			if (!observation.shadowImmunitySeen)
			{
				return Optional.of(MistakeKind.SHADOW_SPECIAL_GLYPH_MISS);
			}
			return Optional.of(MistakeKind.SHADOW_SPECIAL_HIT);
		}

		if (observation.flameImpactSeen && !observation.protectFromMagic)
		{
			return Optional.of(MistakeKind.MAGIC_PRAYER_MISS);
		}

		if (observation.shadowImpactSeen && !observation.protectFromMissiles)
		{
			return Optional.of(MistakeKind.RANGED_PRAYER_MISS);
		}

		if (observation.meleeAnimationSeen && !observation.protectFromMelee)
		{
			return Optional.of(MistakeKind.MELEE_PRAYER_MISS);
		}

		return Optional.empty();
	}
}
