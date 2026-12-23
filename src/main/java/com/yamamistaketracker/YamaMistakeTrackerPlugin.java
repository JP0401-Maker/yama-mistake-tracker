package com.yamamistaketracker;

import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.HeadIcon;
import net.runelite.api.Hitsplat;
import net.runelite.api.HitsplatID;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Prayer;
import net.runelite.api.Projectile;
import net.runelite.api.WorldView;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.GraphicsObjectCreated;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
	name = "Yama Mistake Tracker",
	description = "Logs Yama mistakes only after the punish has already happened",
	tags = {"yama", "boss", "pvm", "mistake"}
)
public class YamaMistakeTrackerPlugin extends Plugin
{
	private static final int EVIDENCE_TICKS = 2;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private YamaMistakeTrackerConfig config;

	private YamaMistakePanel panel;
	private NavigationButton navButton;

	private boolean fightActive;
	private NPC yama;

	private int fireSpecialTick = -100;
	private int shadowSpecialTick = -100;
	private int meleeTick = -100;
	private int voidFlareTick = -100;

	private final Map<String, Integer> flameImpactTick = new HashMap<>();
	private final Map<String, Integer> shadowImpactTick = new HashMap<>();
	private final Map<String, Integer> flareImpactTick = new HashMap<>();
	private final Map<String, PrayerSnapshot> previousPrayers = new HashMap<>();
	private final Map<String, PrayerSnapshot> currentPrayers = new HashMap<>();
	private final Set<String> recordedThisTick = new HashSet<>();
	private final List<String> fightLines = new ArrayList<>();

	@Provides
	YamaMistakeTrackerConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(YamaMistakeTrackerConfig.class);
	}

	@Override
	protected void startUp()
	{
		panel = new YamaMistakePanel();
		BufferedImage icon = ImageUtil.loadImageResource(getClass(), "icon.png");
		navButton = NavigationButton.builder()
			.tooltip("Yama Mistake Tracker")
			.icon(icon)
			.priority(6)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);
		clientThread.invokeLater(this::scanForYama);
	}

	@Override
	protected void shutDown()
	{
		clientToolbar.removeNavigation(navButton);
		resetFight(false);
		panel = null;
		navButton = null;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING)
		{
			resetFight(false);
		}
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		if (event.getNpc().getId() == YamaIds.YAMA)
		{
			startFight(event.getNpc());
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		if (event.getNpc() == yama || event.getNpc().getId() == YamaIds.YAMA)
		{
			endFight();
		}
	}

	@Subscribe
	public void onGameTick(GameTick tick)
	{
		recordedThisTick.clear();
		previousPrayers.clear();
		previousPrayers.putAll(currentPrayers);
		currentPrayers.clear();
		snapshotPlayers();
		observeYamaAnimation();
		observeProjectiles();
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (!fightActive)
		{
			return;
		}

		Actor actor = event.getActor();
		if (actor instanceof NPC)
		{
			NPC npc = (NPC) actor;
			if (npc.getId() == YamaIds.YAMA && npc.getAnimation() == YamaIds.MELEE_ANIMATION)
			{
				meleeTick = client.getTickCount();
			}
			if (npc.getId() == YamaIds.YAMA && npc.getAnimation() == YamaIds.STOMP_ANIMATION)
			{
				shadowSpecialTick = client.getTickCount();
			}
			if (npc.getId() == YamaIds.VOID_FLARE && npc.getAnimation() == YamaIds.VOID_FLARE_EXPLODE_ANIMATION)
			{
				voidFlareTick = client.getTickCount();
			}
			if (npc.getId() == YamaIds.METEOR_NPC)
			{
				fireSpecialTick = client.getTickCount();
			}
		}
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		if (!fightActive)
		{
			return;
		}
		noteProjectile(event.getProjectile().getId());
	}

	@Subscribe
	public void onGraphicsObjectCreated(GraphicsObjectCreated event)
	{
		if (!fightActive || event.getGraphicsObject() == null)
		{
			return;
		}
		noteProjectile(event.getGraphicsObject().getId());
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (!fightActive)
		{
			return;
		}

		Actor actor = event.getActor();
		if (!(actor instanceof Player))
		{
			return;
		}

		Player player = (Player) actor;
		if (!shouldTrack(player))
		{
			return;
		}

		Hitsplat hitsplat = event.getHitsplat();
		observePlayerGraphics(player);

		HitObservation observation = observationFor(player, false, hitsplat.getAmount(), skipped(hitsplat));
		record(player, observation);
	}

	@Subscribe
	public void onActorDeath(ActorDeath event)
	{
		if (!fightActive || !(event.getActor() instanceof Player))
		{
			return;
		}

		Player player = (Player) event.getActor();
		if (!shouldTrack(player))
		{
			return;
		}

		record(player, observationFor(player, true, 0, false));
	}

	private void startFight(NPC npc)
	{
		yama = npc;
		if (fightActive)
		{
			return;
		}
		fightActive = true;
		fightLines.clear();
		clearEvidence();
		refreshPanel();
	}

	private void endFight()
	{
		fightActive = false;
		yama = null;
		refreshPanel();
	}

	private void resetFight(boolean keepPanel)
	{
		fightActive = false;
		yama = null;
		fightLines.clear();
		clearEvidence();
		if (panel != null && !keepPanel)
		{
			panel.clear();
		}
	}

	private void scanForYama()
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		WorldView worldView = client.getTopLevelWorldView();
		if (worldView == null)
		{
			return;
		}
		for (NPC npc : worldView.npcs())
		{
			if (npc.getId() == YamaIds.YAMA)
			{
				startFight(npc);
				return;
			}
		}
	}

	private void snapshotPlayers()
	{
		WorldView worldView = client.getTopLevelWorldView();
		if (worldView == null)
		{
			return;
		}
		for (Player player : worldView.players())
		{
			if (player == null || player.getName() == null)
			{
				continue;
			}
			currentPrayers.put(player.getName(), prayerSnapshot(player));
			observePlayerGraphics(player);
		}
	}

	private void observeYamaAnimation()
	{
		if (yama == null)
		{
			return;
		}
		int animation = yama.getAnimation();
		if (animation == YamaIds.MELEE_ANIMATION)
		{
			meleeTick = client.getTickCount();
		}
		if (animation == YamaIds.STOMP_ANIMATION)
		{
			shadowSpecialTick = client.getTickCount();
		}
	}

	private void observeProjectiles()
	{
		for (Projectile projectile : client.getProjectiles())
		{
			noteProjectile(projectile.getId());
		}
	}

	private void observePlayerGraphics(Player player)
	{
		if (player.getName() == null)
		{
			return;
		}
		String name = player.getName();
		int tick = client.getTickCount();
		if (player.hasSpotAnim(YamaIds.PLAYER_FIRE_IMPACT) || player.hasSpotAnim(YamaIds.PLAYER_FIRE_IMPACT_END))
		{
			flameImpactTick.put(name, tick);
		}
		if (player.hasSpotAnim(YamaIds.PLAYER_SHADOW_IMPACT)
			|| player.hasSpotAnim(YamaIds.PLAYER_SHADOW_IMPACT_END)
			|| player.hasSpotAnim(YamaIds.PLAYER_SHADOW_IMPACT_START))
		{
			shadowImpactTick.put(name, tick);
		}
		if (player.hasSpotAnim(YamaIds.VOID_FLARE_HUMAN_IMPACT_RED)
			|| player.hasSpotAnim(YamaIds.VOID_FLARE_HUMAN_IMPACT_BLUE))
		{
			flareImpactTick.put(name, tick);
			voidFlareTick = tick;
		}
	}

	private void noteProjectile(int id)
	{
		int tick = client.getTickCount();
		if (YamaIds.isFireSpecialProjectile(id))
		{
			fireSpecialTick = tick;
		}
		else if (YamaIds.isShadowSpecialProjectile(id))
		{
			shadowSpecialTick = tick;
		}
		else if (YamaIds.isVoidFlareHumanImpact(id))
		{
			voidFlareTick = tick;
		}
	}

	private HitObservation observationFor(Player player, boolean death, int damage, boolean skipped)
	{
		String name = player.getName() == null ? "" : player.getName();
		int tick = client.getTickCount();
		PrayerSnapshot prayers = combinedPrayers(name, player);
		boolean fireImmunity = player.hasSpotAnim(YamaIds.FIRE_IMMUNITY);
		boolean shadowImmunity = player.hasSpotAnim(YamaIds.SHADOW_IMMUNITY);

		return new HitObservation(
			fightActive,
			death,
			damage,
			skipped,
			recent(flameImpactTick.get(name), tick),
			recent(shadowImpactTick.get(name), tick),
			recent(meleeTick, tick),
			recent(fireSpecialTick, tick),
			recent(shadowSpecialTick, tick),
			recent(flareImpactTick.get(name), tick),
			prayers.magic,
			prayers.missiles,
			prayers.melee,
			fireImmunity,
			shadowImmunity
		);
	}

	private void record(Player player, HitObservation observation)
	{
		Optional<MistakeKind> kind = MistakeClassifier.classify(observation);
		if (!kind.isPresent())
		{
			return;
		}

		String name = player.getName() == null ? "Player" : player.getName();
		String key = name + ":" + kind.get() + ":" + client.getTickCount();
		if (!recordedThisTick.add(key))
		{
			return;
		}

		String line = MistakeChat.panelLine(name, kind.get());
		fightLines.add(line);
		refreshPanel();

		if (config.chatMessages())
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", MistakeChat.line(kind.get()), null);
		}

		if (config.overheadText())
		{
			player.setOverheadText(MistakeChat.line(kind.get()));
			player.setOverheadCycle(150);
		}
	}

	private void refreshPanel()
	{
		if (panel != null)
		{
			panel.showFight(fightActive, new ArrayList<>(fightLines));
		}
	}

	private boolean shouldTrack(Player player)
	{
		Player local = client.getLocalPlayer();
		if (local != null && player == local)
		{
			return true;
		}
		return config.partnerMistakes();
	}

	private PrayerSnapshot combinedPrayers(String name, Player player)
	{
		PrayerSnapshot previous = previousPrayers.getOrDefault(name, PrayerSnapshot.NONE);
		PrayerSnapshot current = currentPrayers.getOrDefault(name, prayerSnapshot(player));
		return new PrayerSnapshot(
			previous.magic || current.magic,
			previous.missiles || current.missiles,
			previous.melee || current.melee
		);
	}

	private PrayerSnapshot prayerSnapshot(Player player)
	{
		Player local = client.getLocalPlayer();
		if (local != null && player == local)
		{
			return new PrayerSnapshot(
				prayerActive(Prayer.PROTECT_FROM_MAGIC),
				prayerActive(Prayer.PROTECT_FROM_MISSILES),
				prayerActive(Prayer.PROTECT_FROM_MELEE)
			);
		}

		HeadIcon icon = player.getOverheadIcon();
		return new PrayerSnapshot(
			icon == HeadIcon.MAGIC || icon == HeadIcon.RANGE_MAGE || icon == HeadIcon.MAGE_MELEE || icon == HeadIcon.RANGE_MAGE_MELEE,
			icon == HeadIcon.RANGED || icon == HeadIcon.RANGE_MAGE || icon == HeadIcon.RANGE_MELEE || icon == HeadIcon.RANGE_MAGE_MELEE,
			icon == HeadIcon.MELEE || icon == HeadIcon.RANGE_MELEE || icon == HeadIcon.MAGE_MELEE || icon == HeadIcon.RANGE_MAGE_MELEE
		);
	}

	private boolean prayerActive(Prayer prayer)
	{
		return client.getVarbitValue(prayer.getVarbit()) == 1;
	}

	private static boolean skipped(Hitsplat hitsplat)
	{
		int type = hitsplat.getHitsplatType();
		return type == HitsplatID.HEAL
			|| type == HitsplatID.POISON
			|| type == HitsplatID.VENOM
			|| type == HitsplatID.PRAYER_DRAIN
			|| type == HitsplatID.DISEASE;
	}

	private static boolean recent(Integer seenTick, int now)
	{
		return seenTick != null && now - seenTick <= EVIDENCE_TICKS && now >= seenTick;
	}

	private static boolean recent(int seenTick, int now)
	{
		return now - seenTick <= EVIDENCE_TICKS && now >= seenTick;
	}

	private void clearEvidence()
	{
		fireSpecialTick = -100;
		shadowSpecialTick = -100;
		meleeTick = -100;
		voidFlareTick = -100;
		flameImpactTick.clear();
		shadowImpactTick.clear();
		flareImpactTick.clear();
		previousPrayers.clear();
		currentPrayers.clear();
		recordedThisTick.clear();
	}

	private static final class PrayerSnapshot
	{
		static final PrayerSnapshot NONE = new PrayerSnapshot(false, false, false);

		final boolean magic;
		final boolean missiles;
		final boolean melee;

		PrayerSnapshot(boolean magic, boolean missiles, boolean melee)
		{
			this.magic = magic;
			this.missiles = missiles;
			this.melee = melee;
		}
	}
}
