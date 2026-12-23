package com.yamamistaketracker;

/**
 * Past-tense descriptions of a punish that has already happened.
 * Lines never tell the player what to pray, where to stand, or what comes next.
 */
final class MistakeChat
{
	private MistakeChat()
	{
	}

	static String line(MistakeKind kind)
	{
		switch (kind)
		{
			case DEATH:
				return "A death was recorded during the fight.";
			case MAGIC_PRAYER_MISS:
				return "The flame cue had already shown, and Protect from Magic was not up.";
			case RANGED_PRAYER_MISS:
				return "The shadow cue had already shown, and Protect from Missiles was not up.";
			case MELEE_PRAYER_MISS:
				return "A melee hit landed, and Protect from Melee was not up.";
			case FIRE_SPECIAL_GLYPH_MISS:
				return "The fire special hit, and the Glyph of Fire protection was not up.";
			case SHADOW_SPECIAL_GLYPH_MISS:
				return "The shadow special hit, and the Glyph of Shadow protection was not up.";
			case FIRE_SPECIAL_HIT:
				return "The fire special hit.";
			case SHADOW_SPECIAL_HIT:
				return "The shadow special hit.";
			case SPECIAL_HIT:
				return "The special hit.";
			case VOID_FLARE_HIT:
				return "A void flare explosion hit.";
			default:
				return "A mistake was recorded after the punish.";
		}
	}

	static String panelLine(String playerName, MistakeKind kind)
	{
		String name = playerName == null || playerName.isEmpty() ? "Player" : playerName;
		return name + ": " + line(kind);
	}

	/**
	 * First-person line the character says after the punish has already happened.
	 */
	static String overheadLine(MistakeKind kind)
	{
		switch (kind)
		{
			case DEATH:
				return "I died during that fight.";
			case MAGIC_PRAYER_MISS:
				return "I should have prayed differently. I saw flames.";
			case RANGED_PRAYER_MISS:
				return "I should have prayed differently. I saw the shadow attack.";
			case MELEE_PRAYER_MISS:
				return "I should have prayed differently. That was a melee hit.";
			case FIRE_SPECIAL_GLYPH_MISS:
				return "I probably should have stepped on a glyph when I saw fire.";
			case SHADOW_SPECIAL_GLYPH_MISS:
				return "I probably should have stepped on a glyph when I saw shadow.";
			case FIRE_SPECIAL_HIT:
				return "The fire special already hit me.";
			case SHADOW_SPECIAL_HIT:
				return "The shadow special already hit me.";
			case SPECIAL_HIT:
				return "The special already hit me.";
			case VOID_FLARE_HIT:
				return "A void flare explosion already hit me.";
			default:
				return "That mistake already happened.";
		}
	}
}
