package com.yamamistaketracker;

import org.junit.Assert;
import org.junit.Test;

public class MistakeChatTest
{
	@Test
	public void prayerMissLinesArePastTenseAndMatchThePlan()
	{
		Assert.assertEquals(
			"The flame cue had already shown, and Protect from Magic was not up.",
			MistakeChat.line(MistakeKind.MAGIC_PRAYER_MISS));
		Assert.assertEquals(
			"The shadow cue had already shown, and Protect from Missiles was not up.",
			MistakeChat.line(MistakeKind.RANGED_PRAYER_MISS));
		Assert.assertEquals(
			"A melee hit landed, and Protect from Melee was not up.",
			MistakeChat.line(MistakeKind.MELEE_PRAYER_MISS));
	}

	@Test
	public void glyphLinesDescribeTheMissThatAlreadyHappened()
	{
		Assert.assertEquals(
			"The fire special hit, and the Glyph of Fire protection was not up.",
			MistakeChat.line(MistakeKind.FIRE_SPECIAL_GLYPH_MISS));
		Assert.assertEquals(
			"The shadow special hit, and the Glyph of Shadow protection was not up.",
			MistakeChat.line(MistakeKind.SHADOW_SPECIAL_GLYPH_MISS));
		Assert.assertEquals("The special hit.", MistakeChat.line(MistakeKind.SPECIAL_HIT));
	}

	@Test
	public void everyLineAvoidsLiveCoaching()
	{
		for (MistakeKind kind : MistakeKind.values())
		{
			String line = MistakeChat.line(kind).toLowerCase();
			Assert.assertFalse(line.contains("pray "));
			Assert.assertFalse(line.startsWith("pray"));
			Assert.assertFalse(line.contains("you should"));
			Assert.assertFalse(line.contains("step on"));
			Assert.assertFalse(line.contains("stand here"));
			Assert.assertFalse(line.contains("stand on"));
			Assert.assertFalse(line.contains("next attack"));
			Assert.assertFalse(line.contains("next prayer"));
			Assert.assertFalse(line.contains("switch"));
		}
	}

	@Test
	public void panelLineNamesThePlayerAndKeepsThePastTenseSentence()
	{
		Assert.assertEquals(
			"Alex: The fire special hit, and the Glyph of Fire protection was not up.",
			MistakeChat.panelLine("Alex", MistakeKind.FIRE_SPECIAL_GLYPH_MISS));
	}

	@Test
	public void overheadLinesUseTheCharacterVoiceAfterThePunish()
	{
		Assert.assertEquals(
			"I should have prayed differently. I saw flames.",
			MistakeChat.overheadLine(MistakeKind.MAGIC_PRAYER_MISS));
		Assert.assertEquals(
			"I probably should have stepped on a glyph when I saw fire.",
			MistakeChat.overheadLine(MistakeKind.FIRE_SPECIAL_GLYPH_MISS));
		Assert.assertEquals(
			"I probably should have stepped on a glyph when I saw shadow.",
			MistakeChat.overheadLine(MistakeKind.SHADOW_SPECIAL_GLYPH_MISS));
	}

	@Test
	public void overheadLinesStayAfterTheFact()
	{
		for (MistakeKind kind : MistakeKind.values())
		{
			String line = MistakeChat.overheadLine(kind).toLowerCase();
			Assert.assertFalse(line.contains("pray magic"));
			Assert.assertFalse(line.contains("pray missiles"));
			Assert.assertFalse(line.contains("pray melee"));
			Assert.assertFalse(line.contains("next attack"));
			Assert.assertFalse(line.contains("next prayer"));
			Assert.assertFalse(line.contains("stand here"));
		}
	}
}
