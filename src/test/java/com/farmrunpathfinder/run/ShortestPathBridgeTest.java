package com.farmrunpathfinder.run;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;
import com.farmrunpathfinder.data.Location;
import com.farmrunpathfinder.data.travel.TravelMethod;
import com.farmrunpathfinder.route.Departure;
import com.farmrunpathfinder.route.RouteStop;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/**
 * The walk-only overrides only work if every key and value is one Shortest Path knows: an unknown one is
 * ignored and the player's own setting wins (the "NONE" vs "None" bug sent elzerma to a bank, 2026-10-11).
 */
public class ShortestPathBridgeTest
{
	/** Shortest Path's transport, bank and hint config keys at commit ede6ea3 (config-items.tsv). */
	private static final Set<String> KNOWN_KEYS = new HashSet<>(Arrays.asList(
		"teleportationItemsEnabled", "useTeleportationTablets", "useSpellbookSwap", "showTransportInfo",
		"highlightBankPickupItems", "highlightInventoryItems", "highlightSpellbookSpells", "includeBankPath",
		"showBankPickupInfo", "useAgilityShortcuts", "useBoats", "useCanoes", "useCharterShips", "useFairyRings",
		"useGnomeGliders", "useGrappleShortcuts", "useHotAirBalloons", "useMagicCarpets", "useMagicMushtrees",
		"useMinecarts", "usePoh", "usePohFairyRing", "usePohMountedItems", "usePohObelisk", "usePohSpiritTree",
		"useQuetzals", "useSailingMoves", "useSeasonalTransports", "useShips", "useSpiritTrees",
		"useTeleportationItems", "useTeleportationLevers", "useTeleportationMinigames", "useTeleportationPortals",
		"useTeleportationPortalsPoh", "useTeleportationSpells", "useTeleportationSpellsHome",
		"useWildernessObelisks"));
	/** Its TeleportationItem names, matched exactly. */
	private static final Set<String> TELEPORTATION_ITEMS = new HashSet<>(Arrays.asList("None", "Inventory",
		"Inventory (perm)", "Inventory and Bank", "Inventory and Bank (perm)", "Unlocked", "Unlocked (perm)", "All",
		"All (perm)"));

	@Test
	public void everyOverrideIsAKeyShortestPathKnows()
	{
		for (String key : ShortestPathBridge.WALK_ONLY.keySet())
		{
			assertTrue(key, KNOWN_KEYS.contains(key));
		}
	}

	@Test
	public void theLineBeforeATeleportUsesOnlyTheStepsKindOfTravel()
	{
		final Map<String, Object> spell = ShortestPathBridge.waysFor(stop(TravelMethod.CAMELOT_TELEPORT, Departure.DIRECT));
		assertEquals(true, spell.get("useTeleportationSpells"));
		assertEquals("Inventory", spell.get("useTeleportationItems"));
		assertEquals(false, spell.get("useSpiritTrees"));
		final Map<String, Object> cloak = ShortestPathBridge.waysFor(stop(TravelMethod.ARDOUGNE_CLOAK_FARM, Departure.DIRECT));
		assertEquals(false, cloak.get("useTeleportationSpells"));
		assertEquals("Inventory", cloak.get("useTeleportationItems"));
		// Several hops, or no method of the plugin's: any way, but never by a bank
		final Map<String, Object> atlas = ShortestPathBridge.waysFor(stop(null, Departure.ATLAS));
		assertEquals(ShortestPathBridge.ANY_WAY, atlas);
		assertEquals(false, atlas.get("includeBankPath"));
		for (Map<String, Object> ways : Arrays.asList(spell, cloak, atlas))
		{
			assertTrue(KNOWN_KEYS.containsAll(ways.keySet()));
			assertTrue(TELEPORTATION_ITEMS.contains(ways.get("useTeleportationItems")));
		}
	}

	private static RouteStop stop(TravelMethod method, Departure departure)
	{
		return new RouteStop(Location.CATHERBY, method, departure, 10, false);
	}

	@Test
	public void teleportItemsAreOffByTheirExactName()
	{
		final Object value = ShortestPathBridge.WALK_ONLY.get("useTeleportationItems");
		assertEquals("None", value);
		assertTrue(TELEPORTATION_ITEMS.contains(value));
	}

	@Test
	public void aLineIsAskedForOnceAfterALanding()
	{
		final WorldPoint herb = new WorldPoint(3058, 3311, 0);
		assertTrue(ShortestPathBridge.sends(herb, null, false));
		assertFalse(ShortestPathBridge.sends(herb, herb, false));
		// Carried somewhere: the same target goes once more, as does a new one, but the old one isn't sent first
		// (elzerma, 2026-10-30)
		assertTrue(ShortestPathBridge.sends(herb, herb, true));
		assertTrue(ShortestPathBridge.sends(new WorldPoint(3050, 3307, 0), herb, true));
	}

	@Test
	public void everyWayToTravelButWalkingIsOff()
	{
		// Agility shortcuts are walking, so they stay as the player has them
		for (String key : KNOWN_KEYS)
		{
			if (key.startsWith("use") && !key.equals("useAgilityShortcuts") && !key.equals("useTeleportationItems"))
			{
				final Map<String, Object> overrides = ShortestPathBridge.WALK_ONLY;
				assertEquals(key, Boolean.FALSE, overrides.get(key));
			}
		}
	}
}
