package com.farmrunpathfinder.data;

import com.farmrunpathfinder.data.travel.TravelTimes;
import com.farmrunpathfinder.settings.RunConfig;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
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
	public void seaweedGrowsThenIsPicked()
	{
		decodes(PatchType.SEAWEED, 3, null, PatchState.EMPTY, 0);
		decodes(PatchType.SEAWEED, 4, Crop.SEAWEED, PatchState.GROWING, 0);
		decodes(PatchType.SEAWEED, 7, Crop.SEAWEED, PatchState.GROWING, 3);
		decodes(PatchType.SEAWEED, 8, Crop.SEAWEED, PatchState.HARVESTABLE, 0);
		decodes(PatchType.SEAWEED, 10, Crop.SEAWEED, PatchState.HARVESTABLE, 2);
		decodes(PatchType.SEAWEED, 11, Crop.SEAWEED, PatchState.DISEASED, 1);
		decodes(PatchType.SEAWEED, 14, Crop.SEAWEED, PatchState.DEAD, 1);
		assertFalse(PatchType.SEAWEED.isHealthChecked());
		assertTrue(PatchType.SEAWEED.isProtectable());
		assertEquals(40, Crop.SEAWEED.getGrowthMinutes());
	}

	@Test
	public void celastrusIsCheckedThenBarkIsPicked()
	{
		decodes(PatchType.CELASTRUS, 8, Crop.CELASTRUS, PatchState.GROWING, 0);
		decodes(PatchType.CELASTRUS, 13, Crop.CELASTRUS, PatchState.CHECK_HEALTH, 5);
		decodes(PatchType.CELASTRUS, 14, Crop.CELASTRUS, PatchState.HARVESTABLE, 3);
		decodes(PatchType.CELASTRUS, 17, Crop.CELASTRUS, PatchState.HARVESTABLE, 0);
		decodes(PatchType.CELASTRUS, 28, Crop.CELASTRUS, PatchState.STUMP, 0);
		assertTrue(PatchType.CELASTRUS.isHealthChecked());
		assertTrue(PatchType.CELASTRUS.harvestsBeforeClear());
		assertEquals(800, Crop.CELASTRUS.getGrowthMinutes());
		assertEquals(8, Crop.CELASTRUS.getPaymentQuantity());
	}

	@Test
	public void redwoodIsCheckedThenLeftGrown()
	{
		decodes(PatchType.REDWOOD, 8, Crop.REDWOOD, PatchState.GROWING, 0);
		decodes(PatchType.REDWOOD, 37, Crop.REDWOOD, PatchState.CHECK_HEALTH, 10);
		decodes(PatchType.REDWOOD, 41, Crop.REDWOOD, PatchState.HARVESTABLE, 0);
		assertTrue(PatchType.REDWOOD.isHealthChecked());
		assertFalse(PatchType.REDWOOD.harvestsBeforeClear());
		assertEquals(6400, Crop.REDWOOD.getGrowthMinutes());
		assertEquals(6, Crop.REDWOOD.getPaymentQuantity());
		assertEquals(ItemID.DRAGONFRUIT, Crop.REDWOOD.getPaymentItemId());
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
