package com.yamamistaketracker;

import java.util.Optional;
import org.junit.Assert;
import org.junit.Test;

public class MistakeClassifierTest
{
	@Test
	public void ignoresHitsOutsideTheFight()
	{
		Assert.assertFalse(MistakeClassifier.classify(hit(false, false, 20, false, true, false, false, false, false, false, false, false, false, false, false)).isPresent());
	}

	@Test
	public void recordsDeathDuringTheFight()
	{
		Assert.assertEquals(Optional.of(MistakeKind.DEATH), MistakeClassifier.classify(death()));
	}

	@Test
	public void recordsMagicPrayerMissOnlyAfterFlameImpactAndMissingPrayer()
	{
		Assert.assertEquals(
			Optional.of(MistakeKind.MAGIC_PRAYER_MISS),
			MistakeClassifier.classify(hit(true, false, 30, false, true, false, false, false, false, false, false, true, true, false, false)));
	}

	@Test
	public void doesNotRecordMagicHitWhenProtectFromMagicWasUp()
	{
		Assert.assertFalse(MistakeClassifier.classify(hit(true, false, 30, false, true, false, false, false, false, false, true, false, false, false, false)).isPresent());
	}

	@Test
	public void recordsRangedPrayerMissAfterShadowImpact()
	{
		Assert.assertEquals(
			Optional.of(MistakeKind.RANGED_PRAYER_MISS),
			MistakeClassifier.classify(hit(true, false, 28, false, false, true, false, false, false, false, true, false, true, false, false)));
	}

	@Test
	public void recordsMeleePrayerMissAfterMeleeAnimation()
	{
		Assert.assertEquals(
			Optional.of(MistakeKind.MELEE_PRAYER_MISS),
			MistakeClassifier.classify(hit(true, false, 40, false, false, false, true, false, false, false, true, true, false, false, false)));
	}

	@Test
	public void doesNotRecordMeleeHitWhenProtectFromMeleeWasUp()
	{
		Assert.assertFalse(MistakeClassifier.classify(hit(true, false, 6, false, false, false, true, false, false, false, false, false, true, false, false)).isPresent());
	}

	@Test
	public void recordsFireSpecialAndMissingGlyphProtection()
	{
		Assert.assertEquals(
			Optional.of(MistakeKind.FIRE_SPECIAL_GLYPH_MISS),
			MistakeClassifier.classify(hit(true, false, 50, false, false, false, false, true, false, false, true, true, true, false, false)));
	}

	@Test
	public void recordsOnlyThatTheFireSpecialHitWhenImmunityWasVisible()
	{
		Assert.assertEquals(
			Optional.of(MistakeKind.FIRE_SPECIAL_HIT),
			MistakeClassifier.classify(hit(true, false, 50, false, false, false, false, true, false, false, true, true, true, true, false)));
	}

	@Test
	public void recordsShadowSpecialAndMissingGlyphProtection()
	{
		Assert.assertEquals(
			Optional.of(MistakeKind.SHADOW_SPECIAL_GLYPH_MISS),
			MistakeClassifier.classify(hit(true, false, 44, false, false, false, false, false, true, false, true, true, true, false, false)));
	}

	@Test
	public void recordsOnlyThatTheSpecialHitWhenFireAndShadowEvidenceConflict()
	{
		Assert.assertEquals(
			Optional.of(MistakeKind.SPECIAL_HIT),
			MistakeClassifier.classify(hit(true, false, 44, false, false, false, false, true, true, false, true, true, true, false, false)));
	}

	@Test
	public void recordsVoidFlareExplosionAfterTheHit()
	{
		Assert.assertEquals(
			Optional.of(MistakeKind.VOID_FLARE_HIT),
			MistakeClassifier.classify(hit(true, false, 42, false, false, false, false, false, false, true, true, true, true, false, false)));
	}

	@Test
	public void ignoresPoisonAndZeroDamage()
	{
		Assert.assertFalse(MistakeClassifier.classify(hit(true, false, 8, true, true, false, false, false, false, false, false, false, false, false, false)).isPresent());
		Assert.assertFalse(MistakeClassifier.classify(hit(true, false, 0, false, true, false, false, false, false, false, false, false, false, false, false)).isPresent());
	}

	@Test
	public void doesNotGuessAPrayerMissWithoutAConfirmedCue()
	{
		Assert.assertFalse(MistakeClassifier.classify(hit(true, false, 30, false, false, false, false, false, false, false, false, false, false, false, false)).isPresent());
	}

	private static HitObservation death()
	{
		return new HitObservation(true, true, 0, false, false, false, false, false, false, false, false, false, false, false, false);
	}

	private static HitObservation hit(
		boolean fightActive,
		boolean death,
		int damage,
		boolean skipped,
		boolean flame,
		boolean shadow,
		boolean melee,
		boolean fireSpecial,
		boolean shadowSpecial,
		boolean flare,
		boolean magic,
		boolean missiles,
		boolean meleePray,
		boolean fireImmunity,
		boolean shadowImmunity)
	{
		return new HitObservation(
			fightActive,
			death,
			damage,
			skipped,
			flame,
			shadow,
			melee,
			fireSpecial,
			shadowSpecial,
			flare,
			magic,
			missiles,
			meleePray,
			fireImmunity,
			shadowImmunity);
	}
}
