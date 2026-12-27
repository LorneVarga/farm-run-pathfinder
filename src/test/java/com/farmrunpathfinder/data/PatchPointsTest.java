package com.farmrunpathfinder.data;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import java.util.HashSet;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

public class PatchPointsTest
{
	@Test
	public void patchesSharingAVarbitAreFarApart()
	{
		// The scene tracker matches patch objects by varbit within 30 tiles of a point, nearest first
		for (Patch a : Patch.values())
		{
			for (Patch b : Patch.values())
			{
				// Bounds keep some apart: the game sends the Catherby allotments' varbits only away from the fruit tree.
				// A varbit is only sent with the region, so patches that never share a loaded scene are left alone.
				if (a.ordinal() < b.ordinal() && a.getVarbitId() == b.getVarbitId()
					&& sharesRegion(a, b)
					&& a.isInBounds(PatchPoints.of(b)) && b.isInBounds(PatchPoints.of(a)))
				{
					final int distance = PatchPoints.of(a).distanceTo2D(PatchPoints.of(b));
					assertTrue(a + " and " + b + " are only " + distance + " tiles apart", distance > 60);
				}
			}
		}
	}

	private static boolean sharesRegion(Patch a, Patch b)
	{
		if (covers(a, b.getRegionId()) || covers(b, a.getRegionId()))
		{
			return true;
		}
		for (int region : a.getExtraRegionIds())
		{
			if (covers(b, region))
			{
				return true;
			}
		}
		return false;
	}

	private static boolean covers(Patch patch, int region)
	{
		if (patch.getRegionId() == region)
		{
			return true;
		}
		for (int extra : patch.getExtraRegionIds())
		{
			if (extra == region)
			{
				return true;
			}
		}
		return false;
	}

	@Test
	public void everyPatchHasAPointInsideItsOwnRegion()
	{
		for (Patch patch : Patch.values())
		{
			final WorldPoint point = PatchPoints.of(patch);
			assertNotNull(patch.name(), point);

			final Set<Integer> regions = new HashSet<>();
			regions.add(patch.getRegionId());
			for (int region : patch.getExtraRegionIds())
			{
				regions.add(region);
			}
			assertTrue(patch + " point " + point + " is in region " + point.getRegionID(),
				regions.contains(point.getRegionID()));
			assertTrue(patch + " bounds", patch.isInBounds(point));
		}
	}
}
