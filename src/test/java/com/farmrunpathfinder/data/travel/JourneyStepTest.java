package com.farmrunpathfinder.data.travel;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import org.junit.Test;

/** Sprint 10: a journey step says only the way that fits the player's Agility level. */
public class JourneyStepTest
{
	@Test
	public void theShortcutWhenTheyHaveTheLevel()
	{
		assertEquals("Climb the Rocks beside the entrance up to the roof (73 Agility)",
			JourneyStep.STRONGHOLD_ROOF.textFor(73));
	}

	@Test
	public void theWayRoundWhenTheyDont()
	{
		final String text = JourneyStep.STRONGHOLD_ROOF.textFor(72);
		assertEquals("Enter the stronghold, go through the door in the west wall and Climb-up the ladder to the roof",
			text);
		assertFalse(text.contains("Agility"));
	}

	@Test
	public void noShortcutIsTheSameForEveryone()
	{
		assertEquals(JourneyStep.LEAVE_HOUSE.getText(), JourneyStep.LEAVE_HOUSE.textFor(1));
	}

	@Test
	public void seaweedZiplineWhenTheyHaveTheLevel()
	{
		final JourneyStep island = TravelMethod.DIGSITE_PENDANT_UNDERWATER.getRides().get(1);
		assertEquals("Teeth-grip the zipline from the House on the Hill to the bank island (74 Agility)",
			island.textFor(74));
	}

	@Test
	public void seaweedMushtreeAndRowboatWhenTheyDont()
	{
		final JourneyStep island = TravelMethod.DIGSITE_PENDANT_UNDERWATER.getRides().get(1);
		assertEquals(
			"Take the magic mushtree to the Museum Camp or walk north, then the rowboat out to sea to the bank island",
			island.textFor(73));
	}

	@Test
	public void seaweedDiveIsTheLastRide()
	{
		assertEquals("dive", TravelMethod.DIGSITE_PENDANT_UNDERWATER.getRides().get(2).getBrief());
		assertEquals(3, TravelMethod.DIGSITE_PENDANT_UNDERWATER.getRides().size());
	}

	@Test
	public void noStepSaysBothWays()
	{
		for (TravelMethod method : TravelMethod.values())
		{
			for (JourneyStep step : method.getThen())
			{
				assertFalse(method.name(), step.getText().contains("without it"));
			}
		}
	}
}
