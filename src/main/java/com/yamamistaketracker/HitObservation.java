package com.yamamistaketracker;

/**
 * Facts that are already visible after a punish. The classifier does not look ahead.
 */
final class HitObservation
{
	final boolean fightActive;
	final boolean death;
	final int damage;
	final boolean skippedHitsplat;
	final boolean flameImpactSeen;
	final boolean shadowImpactSeen;
	final boolean meleeAnimationSeen;
	final boolean fireSpecialSeen;
	final boolean shadowSpecialSeen;
	final boolean voidFlareImpactSeen;
	final boolean protectFromMagic;
	final boolean protectFromMissiles;
	final boolean protectFromMelee;
	final boolean fireImmunitySeen;
	final boolean shadowImmunitySeen;

	HitObservation(
		boolean fightActive,
		boolean death,
		int damage,
		boolean skippedHitsplat,
		boolean flameImpactSeen,
		boolean shadowImpactSeen,
		boolean meleeAnimationSeen,
		boolean fireSpecialSeen,
		boolean shadowSpecialSeen,
		boolean voidFlareImpactSeen,
		boolean protectFromMagic,
		boolean protectFromMissiles,
		boolean protectFromMelee,
		boolean fireImmunitySeen,
		boolean shadowImmunitySeen)
	{
		this.fightActive = fightActive;
		this.death = death;
		this.damage = damage;
		this.skippedHitsplat = skippedHitsplat;
		this.flameImpactSeen = flameImpactSeen;
		this.shadowImpactSeen = shadowImpactSeen;
		this.meleeAnimationSeen = meleeAnimationSeen;
		this.fireSpecialSeen = fireSpecialSeen;
		this.shadowSpecialSeen = shadowSpecialSeen;
		this.voidFlareImpactSeen = voidFlareImpactSeen;
		this.protectFromMagic = protectFromMagic;
		this.protectFromMissiles = protectFromMissiles;
		this.protectFromMelee = protectFromMelee;
		this.fireImmunitySeen = fireImmunitySeen;
		this.shadowImmunitySeen = shadowImmunitySeen;
	}
}
