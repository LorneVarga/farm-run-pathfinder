package com.farmrunpathfinder.run;

import com.farmrunpathfinder.FarmRunPathfinderConfig;
import com.farmrunpathfinder.data.travel.TravelMethod;
import com.farmrunpathfinder.route.Departure;
import com.farmrunpathfinder.route.RouteStop;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginManager;

/**
 * Asks the Shortest Path plugin (Plugin Hub) to draw the walk for our "run to ..." steps. Uses its public plugin
 * message API ("shortestpath" / "path" with a "target" point and a "config" map of overrides, and "clear"). The
 * overrides switch off every teleport, jewellery, transport, house and bank option for our path only, so it
 * draws just the walk; our own steps cover the travel. The overrides last until "clear", which also puts the
 * player's own Shortest Path settings back. Nothing happens if Shortest Path isn't installed or the "Walking lines"
 * setting is off. Client thread.
 */
@Slf4j
@Singleton
public class ShortestPathBridge
{
	private static final String NAMESPACE = "shortestpath";
	/** Its name in the plugin list. */
	private static final String PLUGIN_NAME = "Shortest Path";
	/** Walking only: agility shortcuts and doors are left as the player has them. */
	static final Map<String, Object> WALK_ONLY;

	static
	{
		final Map<String, Object> config = new HashMap<>();
		// Matched exactly against its TeleportationItem type names ("None", not "NONE"). Anything else is ignored
		// and the player's own setting is used, which sent elzerma to a bank for a teleport item (2026-10-11). Key
		// names checked against Shortest Path's ShortestPathConfig on 2026-10-11 and again at commit 7e81a40 (2026-10-13,
		// ShortestPathBridgeTest pins the list).
		config.put("useTeleportationItems", "None");
		for (String key : new String[]{"teleportationItemsEnabled", "useTeleportationTablets", "useSpellbookSwap",
			"useTeleportationSpells", "useTeleportationSpellsHome", "useFairyRings",
			"useSpiritTrees", "useGnomeGliders", "useQuetzals", "useBoats", "useCanoes", "useCharterShips", "useShips",
			"useHotAirBalloons", "useMagicCarpets", "useMagicMushtrees", "useMinecarts", "useSeasonalTransports",
			"useTeleportationLevers", "useTeleportationMinigames", "useTeleportationPortals", "useWildernessObelisks",
			"usePoh", "usePohFairyRing", "usePohSpiritTree", "usePohObelisk", "useTeleportationPortalsPoh",
			"usePohMountedItems", "useSailingMoves", "useGrappleShortcuts",
			"includeBankPath", "showBankPickupInfo", "highlightBankPickupItems", "highlightInventoryItems",
			"highlightSpellbookSpells"})
		{
			config.put(key, false);
		}
		WALK_ONLY = Collections.unmodifiableMap(config);
	}

	/**
	 * Every way to travel, with teleport items only from what's carried, so a line never sends the player to a bank: for
	 * a leg with several hops, which no single way covers.
	 */
	static final Map<String, Object> ANY_WAY;

	static
	{
		final Map<String, Object> config = new HashMap<>();
		config.put("useTeleportationItems", "Inventory");
		config.put("teleportationItemsEnabled", true);
		config.put("useTeleportationTablets", true);
		config.put("useTeleportationSpells", true);
		config.put("useTeleportationSpellsHome", false);
		config.put("useTeleportationMinigames", false);
		config.put("includeBankPath", false);
		showWhatToClick(config);
		ANY_WAY = Collections.unmodifiableMap(config);
	}

	private final EventBus eventBus;
	private final FarmRunPathfinderConfig config;
	private final PluginManager pluginManager;
	private WorldPoint target;
	/** The ways to travel the drawn line may use. */
	private Map<String, Object> targetWays;
	/** The player was carried somewhere: the next target is sent even if it's the same one. */
	private boolean sendAgain;

	@Inject
	ShortestPathBridge(EventBus eventBus, FarmRunPathfinderConfig config, PluginManager pluginManager)
	{
		this.eventBus = eventBus;
		this.config = config;
		this.pluginManager = pluginManager;
	}

	/**
	 * Our walking lines are on and Shortest Path is there to draw them, so its line shows the way and our steps needn't
	 * spell it out (elzerma, 2026-10-18: "Follow line to patch").
	 */
	public boolean linesShown()
	{
		if (!config.shortestPathLines())
		{
			return false;
		}
		for (Plugin plugin : pluginManager.getPlugins())
		{
			if (PLUGIN_NAME.equals(plugin.getName()) && pluginManager.isPluginEnabled(plugin))
			{
				return true;
			}
		}
		return false;
	}

	private static void showWhatToClick(Map<String, Object> config)
	{
		config.put("showTransportInfo", true);
		config.put("highlightInventoryItems", true);
		config.put("highlightSpellbookSpells", true);
	}

	/**
	 * The ways to travel for the line of a leg not travelled yet: only the kind the step says to take, so the line and
	 * the step agree. Teleport items come from what's carried.
	 */
	static Map<String, Object> waysFor(RouteStop stop)
	{
		final TravelMethod method = stop.getMethod();
		if (stop.getDeparture().isViaHouse() || stop.getDeparture().isByTree() || stop.getAtlas() != null || method == null)
		{
			return ANY_WAY;
		}
		final Map<String, Object> ways = new HashMap<>(WALK_ONLY);
		showWhatToClick(ways);
		switch (method.getKind())
		{
			case SPELL:
				ways.put("useTeleportationSpells", true);
				withCarriedItems(ways);
				break;
			case FAIRY_RING:
				ways.put("useFairyRings", true);
				if (stop.getDeparture() != Departure.FAIRY_RING_NEARBY)
				{
					withCarriedItems(ways);
				}
				break;
			case SPIRIT_TREE:
				ways.put("useSpiritTrees", true);
				break;
			case QUETZAL:
				ways.put("useQuetzals", true);
				if (stop.getDeparture() != Departure.RENU)
				{
					withCarriedItems(ways);
				}
				break;
			case BALLOON:
				ways.put("useHotAirBalloons", true);
				break;
			case HOUSE_PORTAL:
				return ANY_WAY;
			default:
				withCarriedItems(ways);
		}
		return Collections.unmodifiableMap(ways);
	}

	private static void withCarriedItems(Map<String, Object> ways)
	{
		ways.put("useTeleportationItems", "Inventory");
		ways.put("teleportationItemsEnabled", true);
		ways.put("useTeleportationTablets", true);
	}

	/** Draw the walk to {@code point}: no teleports or rides. */
	public void setTarget(WorldPoint point)
	{
		setTarget(point, WALK_ONLY);
	}

	/**
	 * Draw the way to {@code point}, or clear it for null. Only sends a message when the target changes, or once after the
	 * player was carried somewhere.
	 */
	public void setTarget(WorldPoint point, Map<String, Object> ways)
	{
		if (point == null || !config.shortestPathLines())
		{
			clear();
			return;
		}
		if (!sends(point, target, sendAgain || !ways.equals(targetWays)))
		{
			return;
		}
		target = point;
		targetWays = ways;
		sendAgain = false;
		final Map<String, Object> data = new HashMap<>();
		data.put("target", point);
		data.put("config", ways);
		eventBus.post(new PluginMessage(NAMESPACE, "path", data));
		log.debug("Walking line asked for: {} {}", point, LogClock.now());
	}

	/** Whether to ask Shortest Path for this target: a new one, or the same one again after the player was carried. */
	static boolean sends(WorldPoint point, WorldPoint current, boolean again)
	{
		return again || !Objects.equals(point, current);
	}

	/** One of our walking lines is drawn, so Shortest Path is set to walking only until it's cleared. */
	public boolean isDrawing()
	{
		return target != null;
	}

	/**
	 * The player was carried somewhere (a teleport, a boat): the next target is sent even if it's the same one, as a
	 * walk-only line asked for from the other side of the sea has no path and isn't drawn once they land (elzerma,
	 * 2026-10-26). It waits for the guide's next target, given the same tick: sending the old one straight away started a
	 * search Shortest Path dropped at once for the new one (elzerma, 2026-10-30).
	 */
	public void moved()
	{
		sendAgain = target != null;
	}

	public void clear()
	{
		sendAgain = false;
		if (target != null)
		{
			target = null;
			targetWays = null;
			eventBus.post(new PluginMessage(NAMESPACE, "clear"));
			log.debug("Walking line cleared {}", LogClock.now());
		}
	}
}
