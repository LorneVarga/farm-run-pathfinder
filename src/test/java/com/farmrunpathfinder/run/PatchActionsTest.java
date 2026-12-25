package com.farmrunpathfinder.run;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.farmrunpathfinder.settings.EmptyBuckets;
import com.farmrunpathfinder.settings.RunConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

/** Patch actions P1 (docs/plans/patch-actions.md): the stop's produce, its order of work and the new settings. */
public class PatchActionsTest
{
	/** Every item has a noted form here but the dibber and coins, and the notes themselves. */
	private static boolean noted(int id)
	{
		return id != ItemID.DIBBER && id != ItemID.COINS && id != ItemID.Cert.UNIDENTIFIED_IRIT && id != ItemID.Cert.WATERMELON;
	}

	@Test
	public void produceIsWhatWasGainedAndCanBeNoted()
	{
		final Map<Integer, Integer> before = new HashMap<>();
		before.put(ItemID.UNIDENTIFIED_RANARR, 2);
		before.put(ItemID.DIBBER, 1);
		final Map<Integer, Integer> now = new HashMap<>(before);
		now.put(ItemID.UNIDENTIFIED_RANARR, 9);
		now.put(ItemID.WATERMELON, 12);
		now.put(ItemID.WEEDS, 3);
		now.put(ItemID.COINS, 50);
		now.put(ItemID.BUCKET_EMPTY, 2);
		now.put(ItemID.BUCKET_ULTRACOMPOST, 3);
		now.put(ItemID.RAKE, 1);
		final Set<Integer> produce = PatchGuide.produceGained(before, now, PatchActionsTest::noted);
		assertTrue(produce.contains(ItemID.UNIDENTIFIED_RANARR));
		assertTrue(produce.contains(ItemID.WATERMELON));
		// Weeds are dropped, coins and the dibber can't be noted, and nothing gained is no produce
		assertFalse(produce.contains(ItemID.WEEDS));
		assertFalse(produce.contains(ItemID.COINS));
		assertFalse(produce.contains(ItemID.DIBBER));
		// Nor what composting leaves or the leprechaun gives back
		assertFalse(produce.contains(ItemID.BUCKET_EMPTY));
		assertFalse(produce.contains(ItemID.BUCKET_ULTRACOMPOST));
		assertFalse(produce.contains(ItemID.RAKE));
		assertTrue(PatchGuide.produceGained(before, before, PatchActionsTest::noted).isEmpty());

		// Once noted on the leprechaun, the notes gained aren't produce, so the Note step clears (elzerma, 2026-10-28)
		final Map<Integer, Integer> noted = new HashMap<>(before);
		noted.put(ItemID.Cert.UNIDENTIFIED_IRIT, 11);
		noted.put(ItemID.Cert.WATERMELON, 20);
		assertTrue(PatchGuide.produceGained(before, noted, PatchActionsTest::noted).isEmpty());
	}

	@Test
	public void onlyPickingGivesProduce()
	{
		assertTrue(PatchGuide.harvests(StepAdvisor.Action.PICK));
		assertTrue(PatchGuide.harvests(StepAdvisor.Action.CHECK_HEALTH));
		// A staff taken off or compost taken out between patches isn't produce (elzerma, 2026-10-28)
		assertFalse(PatchGuide.harvests(StepAdvisor.Action.NOTE));
		assertFalse(PatchGuide.harvests(StepAdvisor.Action.TAKE_COMPOST));
		assertFalse(PatchGuide.harvests(StepAdvisor.Action.COMPOST));
		assertFalse(PatchGuide.harvests(null));
	}

	@Test
	public void checkScreenshotNamesAreSafe()
	{
		assertEquals("Civitas illa Fortis (Ortus Farm) - note step",
			com.farmrunpathfinder.testing.CheckShots.safe("Civitas illa Fortis (Ortus Farm) - note step"));
		assertEquals("Port Phasmatys - ab", com.farmrunpathfinder.testing.CheckShots.safe("Port Phasmatys - a/b? ..."));
	}

	@Test
	public void compostNotNeededHereIsSpare()
	{
		// elzerma, 2026-10-28: 7 supercompost from the bin and ultracompost for the two allotments still to treat
		final Map<Integer, Integer> inventory = new HashMap<>();
		inventory.put(ItemID.BUCKET_SUPERCOMPOST, 7);
		inventory.put(ItemID.BUCKET_ULTRACOMPOST, 2);
		inventory.put(ItemID.BUCKET_EMPTY, 16);
		final Map<com.farmrunpathfinder.settings.Compost, Integer> need = new java.util.EnumMap<>(com.farmrunpathfinder.settings.Compost.class);
		need.put(com.farmrunpathfinder.settings.Compost.ULTRACOMPOST, 2);
		final Map<com.farmrunpathfinder.settings.Compost, Integer> spare = PatchGuide.spareCompost(inventory, need);
		assertEquals(Integer.valueOf(7), spare.get(com.farmrunpathfinder.settings.Compost.SUPERCOMPOST));
		assertFalse(spare.containsKey(com.farmrunpathfinder.settings.Compost.ULTRACOMPOST));
		assertEquals(1, spare.size());
	}

	@Test
	public void inspectingATreatedPatchCountsItsCompost()
	{
		assertTrue(PatchGuide.INSPECTED_COMPOSTED.matcher("This is an allotment. The soil has been treated with ultracompost. The "
			+ "patch has watermelons growing in it and is at state 1/9.").matches());
		assertFalse(PatchGuide.INSPECTED_COMPOSTED.matcher("This is a hardwood tree patch. The soil has not been treated. The patch "
			+ "is empty and weeded.").matches());
		assertEquals(com.farmrunpathfinder.data.PatchType.ALLOTMENT, PatchGuide.typeNamed("You treat the allotment with ultracompost."));
		// And the special herb patch's own wording, which is not treated (elzerma, 2026-10-30, Troll Stronghold)
		assertFalse(PatchGuide.INSPECTED_COMPOSTED.matcher("This is a very special herb patch. The soil has not been treated. "
			+ "The patch has snapdragon growing in it and is at state 1/5.").matches());
	}

	@Test
	public void cleanedHerbsAreStillTheStopsToNote()
	{
		// elzerma, 2026-10-30: cleaned the irit picked at Catherby, and the visit didn't say to note them
		final Set<Integer> produce = PatchGuide.withCleanForms(java.util.Collections.singleton(ItemID.UNIDENTIFIED_IRIT));
		assertTrue(produce.contains(ItemID.UNIDENTIFIED_IRIT));
		assertTrue(produce.contains(ItemID.IRIT_LEAF));
		assertEquals(java.util.Collections.singleton(ItemID.WATERMELON),
			PatchGuide.withCleanForms(java.util.Collections.singleton(ItemID.WATERMELON)));
	}

	@Test
	public void onlyHerbsTheHerbloreLevelAllowsAreCleaned()
	{
		final Set<Integer> picked = new java.util.LinkedHashSet<>(java.util.Arrays.asList(ItemID.UNIDENTIFIED_IRIT,
			ItemID.UNIDENTIFIED_SNAPDRAGON, ItemID.WATERMELON));
		final Map<Integer, Integer> held = new HashMap<>();
		held.put(ItemID.UNIDENTIFIED_IRIT, 8);
		held.put(ItemID.UNIDENTIFIED_SNAPDRAGON, 7);
		held.put(ItemID.WATERMELON, 14);
		// Irit at 40, snapdragon at 59 Herblore (OSRS Wiki, Herb)
		assertEquals(java.util.Collections.singleton(ItemID.UNIDENTIFIED_IRIT), PatchGuide.cleanable(picked, held, 58));
		assertEquals(2, PatchGuide.cleanable(picked, held, 59).size());
		assertTrue(PatchGuide.cleanable(picked, held, 39).isEmpty());
		// Cleaned already: nothing left to clean
		held.remove(ItemID.UNIDENTIFIED_IRIT);
		assertEquals(java.util.Collections.singleton(ItemID.UNIDENTIFIED_SNAPDRAGON), PatchGuide.cleanable(picked, held, 99));
	}

	@Test
	public void everyHerbCropHasItsGrimyHerb()
	{
		for (com.farmrunpathfinder.data.Crop crop : com.farmrunpathfinder.data.Crop.values())
		{
			if (crop.getType() == com.farmrunpathfinder.data.PatchType.HERB)
			{
				assertTrue(crop.name(), java.util.Arrays.stream(com.farmrunpathfinder.data.GrimyHerb.values())
					.anyMatch(herb -> herb.name().equals(crop.name())));
			}
		}
		assertEquals(com.farmrunpathfinder.data.GrimyHerb.HUASCA, com.farmrunpathfinder.data.GrimyHerb.of(ItemID.UNIDENTIFIED_HUASCA));
		assertEquals(null, com.farmrunpathfinder.data.GrimyHerb.of(ItemID.IRIT_LEAF));
	}

	@Test
	public void onlyPatchesThePlayerIsAtTakeAMessage()
	{
		// elzerma, 2026-10-30: "You treat the herb patch" at Civitas illa Fortis, with the guide on Troll Stronghold, left the
		// Troll Stronghold herb uncomposted as if it had been
		final java.util.List<com.farmrunpathfinder.data.Patch> troll =
			java.util.Collections.singletonList(com.farmrunpathfinder.data.Patch.TROLL_STRONGHOLD_HERB);
		assertTrue(PatchGuide.atHand(troll, java.util.EnumSet.of(com.farmrunpathfinder.data.Patch.CIVITAS_HERB)).isEmpty());
		assertEquals(troll, PatchGuide.atHand(troll, java.util.EnumSet.of(com.farmrunpathfinder.data.Patch.TROLL_STRONGHOLD_HERB)));
	}

	@Test
	public void plantingIsSeenFromTheSeedLeavingAndTheChatMessage()
	{
		final Map<Integer, Integer> before = new HashMap<>();
		before.put(ItemID.IRIT_SEED, 3);
		final Map<Integer, Integer> now = new HashMap<>(before);
		assertFalse(PatchGuide.plantUsed(ItemID.IRIT_SEED, before, now));
		now.put(ItemID.IRIT_SEED, 2);
		assertTrue(PatchGuide.plantUsed(ItemID.IRIT_SEED, before, now));
		// The last one planted leaves none
		now.remove(ItemID.IRIT_SEED);
		assertTrue(PatchGuide.plantUsed(ItemID.IRIT_SEED, before, now));
		// Another item going is not planting
		assertFalse(PatchGuide.plantUsed(ItemID.RANARR_SEED, before, now));

		assertTrue(PatchGuide.PLANTED.matcher("You plant an irit seed in the herb patch.").matches());
		assertTrue(PatchGuide.PLANTED.matcher("You plant 3 watermelon seeds in the allotment.").matches());
		assertFalse(PatchGuide.PLANTED.matcher("You treat the herb patch with ultracompost.").matches());
		assertEquals(com.farmrunpathfinder.data.Patch.FALADOR_HERB, PatchGuide.patchNamed(
			"You plant an irit seed in the herb patch.", java.util.Arrays.asList(com.farmrunpathfinder.data.Patch.FALADOR_HERB,
				com.farmrunpathfinder.data.Patch.FALADOR_ALLOTMENT_NW, com.farmrunpathfinder.data.Patch.FALADOR_ALLOTMENT_SE)));
	}

	@Test
	public void justPlantedCountsUntilTheReadingCatchesUp()
	{
		assertFalse(PatchGuide.plantedRecently(-1, 100));
		assertTrue(PatchGuide.plantedRecently(100, 100));
		assertTrue(PatchGuide.plantedRecently(100, 100 + PatchGuide.PLANTED_GRACE_TICKS));
		// Still read as empty after that: the seed went somewhere else
		assertFalse(PatchGuide.plantedRecently(100, 101 + PatchGuide.PLANTED_GRACE_TICKS));
	}

	@Test
	public void anEmptyPatchJustPlantedAsksForItsCompost()
	{
		final com.farmrunpathfinder.data.Patch herb = com.farmrunpathfinder.data.Patch.FALADOR_HERB;
		final com.farmrunpathfinder.tracking.PatchPrediction empty = new com.farmrunpathfinder.tracking.PatchPrediction(herb,
			null, com.farmrunpathfinder.data.PatchState.EMPTY, 0, 0, 0, 1000, 0,
			com.farmrunpathfinder.tracking.PatchPrediction.Source.THIS_PLUGIN);
		final StepAdvisor.PatchGoal goal = new StepAdvisor.PatchGoal(herb, com.farmrunpathfinder.data.Crop.IRIT, "Irit seed",
			com.farmrunpathfinder.settings.Compost.ULTRACOMPOST, false, null, false, false, false, true);
		assertEquals(StepAdvisor.Action.PLANT, StepAdvisor.advise(goal, empty).getAction());
		final StepAdvisor.Advice advice = StepAdvisor.advise(goal, PatchGuide.asPlanted(empty));
		assertEquals(StepAdvisor.Action.COMPOST, advice.getAction());
		assertEquals("Use ultracompost on the patch", advice.getText());
	}

	@Test
	public void settingsDefaults()
	{
		final RunConfig config = new RunConfig().sanitise();
		assertTrue(config.isNoteProduce());
		assertEquals(EmptyBuckets.DROP, config.getEmptyBuckets());
		config.setEmptyBuckets(null);
		assertEquals(EmptyBuckets.DROP, config.sanitise().getEmptyBuckets());
	}

	@Test
	public void compostBinSettings()
	{
		// P3, as elzerma agreed (2026-10-24): off, ultracompost when on, watermelons for the bin, never snape grass
		final RunConfig config = new RunConfig().sanitise();
		assertFalse(config.isMakeCompost());
		assertTrue(config.isMakeUltracompost());
		assertEquals(java.util.EnumSet.of(com.farmrunpathfinder.data.Crop.WATERMELON), config.getBinCrops());
		config.getBinCrops().add(com.farmrunpathfinder.data.Crop.SNAPE_GRASS);
		config.getBinCrops().add(com.farmrunpathfinder.data.Crop.RANARR);
		config.getBinCrops().add(com.farmrunpathfinder.data.Crop.POTATO);
		assertEquals(java.util.EnumSet.of(com.farmrunpathfinder.data.Crop.WATERMELON, com.farmrunpathfinder.data.Crop.POTATO),
			config.sanitise().getBinCrops());
		assertEquals(ItemID.WATERMELON, com.farmrunpathfinder.data.CompostBin.cropItem(com.farmrunpathfinder.data.Crop.WATERMELON));
		assertEquals(-1, com.farmrunpathfinder.data.CompostBin.cropItem(com.farmrunpathfinder.data.Crop.RANARR));
	}
}
