package com.farmrunpathfinder.run;

import com.farmrunpathfinder.FarmRunPathfinderConfig;
import com.farmrunpathfinder.data.travel.TravelMethod;
import com.farmrunpathfinder.route.Departure;
import com.farmrunpathfinder.route.RouteStop;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.events.PluginMessage;

/**
 * Asks the Shortest Path plugin (Plugin Hub) to draw the way for every step of a run. Uses its public plugin message
 * API ("shortestpath" / "path" with a "target" point and a "config" map of overrides, and "clear"). Before a teleport
 * the overrides leave on only the kind of travel the step says, with items the player carries; once landed they leave
 * only walking. They last until "clear", which also puts the player's own Shortest Path settings back. Nothing happens
 * if Shortest Path isn't installed or the lines setting is off. Client thread.
 */
@Singleton
public class ShortestPathBridge
{
	private static final String NAMESPACE = "shortestpath";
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
	private WorldPoint target;
	/** The ways to travel the drawn line may use. */
	private Map<String, Object> targetWays;

	@Inject
	ShortestPathBridge(EventBus eventBus, FarmRunPathfinderConfig config)
	{
		this.eventBus = eventBus;
		this.config = config;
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
		if (stop.getDeparture().isViaHouse() || stop.getDeparture().isByTree() || method == null)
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

	/** Draw the way to {@code point}, or clear it for null. Only sends a message when the target or its ways change. */
	public void setTarget(WorldPoint point, Map<String, Object> ways)
	{
		if (point == null || !config.shortestPathLines())
		{
			clear();
			return;
		}
		if (point.equals(target) && ways.equals(targetWays))
		{
			return;
		}
		target = point;
		targetWays = ways;
		final Map<String, Object> data = new HashMap<>();
		data.put("target", point);
		data.put("config", ways);
		eventBus.post(new PluginMessage(NAMESPACE, "path", data));
	}

	public void clear()
	{
		if (target != null)
		{
			target = null;
			targetWays = null;
			eventBus.post(new PluginMessage(NAMESPACE, "clear"));
		}
	}
}
