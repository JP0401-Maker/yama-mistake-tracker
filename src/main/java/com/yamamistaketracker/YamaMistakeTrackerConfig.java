package com.yamamistaketracker;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(YamaMistakeTrackerConfig.GROUP)
public interface YamaMistakeTrackerConfig extends Config
{
	String GROUP = "yamamistaketracker";

	@ConfigItem(
		keyName = "chatMessages",
		name = "Chat messages",
		description = "Print a past-tense line after a mistake has already been punished"
	)
	default boolean chatMessages()
	{
		return false;
	}

	@ConfigItem(
		keyName = "overheadText",
		name = "Overhead text",
		description = "Make the character say a first-person line after a mistake has already been punished"
	)
	default boolean overheadText()
	{
		return true;
	}

	@ConfigItem(
		keyName = "partnerMistakes",
		name = "Partner mistakes",
		description = "Include a duo partner's mistakes when those mistakes are already visible"
	)
	default boolean partnerMistakes()
	{
		return true;
	}
}
