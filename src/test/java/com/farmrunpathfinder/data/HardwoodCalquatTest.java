package com.farmrunpathfinder.data;

import com.farmrunpathfinder.data.travel.TravelTimes;
import com.farmrunpathfinder.settings.RunConfig;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

public class HardwoodCalquatTest
{
	private static void decodes(PatchType type, int value, Crop crop, PatchState state, int stage)
	{
		assertEquals(type + " " + value, new DecodedPatch(crop, state, stage), PatchStateDecoder.decode(type, value));
	}

	@Test
	public void mahoganyFromSaplingToStump()
	{
		decodes(PatchType.HARDWOOD, 3, null, PatchState.EMPTY, 0);
		decodes(PatchType.HARDWOOD, 30, Crop.MAHOGANY, PatchState.GROWING, 0);
		decodes(PatchType.HARDWOOD, 37, Crop.MAHOGANY, PatchState.GROWING, 7);
		decodes(PatchType.HARDWOOD, 38, Crop.MAHOGANY, PatchState.CHECK_HEALTH, 8);
		decodes(PatchType.HARDWOOD, 39, Crop.MAHOGANY, PatchState.HARVESTABLE, 0);
		decodes(PatchType.HARDWOOD, 40, Crop.MAHOGANY, PatchState.STUMP, 0);
		decodes(PatchType.HARDWOOD, 41, Crop.MAHOGANY, PatchState.DISEASED, 1);
		decodes(PatchType.HARDWOOD, 54, Crop.MAHOGANY, PatchState.DEAD, 7);
	}

	@Test
	public void calquatKeepsItsFruitOnTheTree()
	{
		decodes(PatchType.CALQUAT, 4, Crop.CALQUAT, PatchState.GROWING, 0);
		decodes(PatchType.CALQUAT, 34, Crop.CALQUAT, PatchState.CHECK_HEALTH, 8);
		decodes(PatchType.CALQUAT, 18, Crop.CALQUAT, PatchState.HARVESTABLE, 6);
		assertTrue(PatchType.CALQUAT.bearsFruit());
		assertFalse(PatchType.HARDWOOD.bearsFruit());
	}

	@Test
	public void fossilIslandVarbitsAreNotReadOnItsStairs()
	{
		assertTrue(Patch.FOSSIL_ISLAND_HARDWOOD_EAST.isInBounds(new WorldPoint(3715, 3835, 0)));
		assertFalse(Patch.FOSSIL_ISLAND_HARDWOOD_EAST.isInBounds(new WorldPoint(3763, 3869, 1)));
		assertFalse(Patch.FOSSIL_ISLAND_HARDWOOD_EAST.isInBounds(new WorldPoint(3753, 3869, 0)));
	}

	@Test
	public void taiBwoWannaiIsAWalkFromBrimhaven()
	{
		assertEquals(Integer.valueOf(107), TravelTimes.walkTiles(Location.BRIMHAVEN, Location.TAI_BWO_WANNAI, 1));
	}

	@Test
	public void olderSettingsStartWithBothPaidToClear()
	{
		final RunConfig config = new RunConfig();
		config.getPayToClear().clear();
		config.setSpecialTreesClearing(null);
		config.sanitise();
		assertTrue(config.getPayToClear().contains(PatchType.HARDWOOD));
		config.getPayToClear().remove(PatchType.HARDWOOD);
		config.sanitise();
		assertFalse(config.getPayToClear().contains(PatchType.HARDWOOD));
	}
}
