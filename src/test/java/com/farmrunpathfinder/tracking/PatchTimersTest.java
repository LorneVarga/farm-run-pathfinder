package com.farmrunpathfinder.tracking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.farmrunpathfinder.access.AccessSnapshot;
import com.farmrunpathfinder.data.Crop;
import com.farmrunpathfinder.data.Patch;
import com.farmrunpathfinder.data.PatchState;
import com.farmrunpathfinder.data.PatchType;
import com.farmrunpathfinder.settings.RunConfig;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Skill;
import org.junit.Test;

public class PatchTimersTest
{
	private static final long NOW = 1_700_000_000L;

	private static PatchPrediction growing(Patch patch, Crop crop, long readyIn)
	{
		return new PatchPrediction(patch, crop, PatchState.GROWING, 1, crop.getStages(), NOW + readyIn, NOW, 0,
			PatchPrediction.Source.THIS_PLUGIN);
	}

	@Test
	public void onlyTickedTypesAndPatches()
	{
		final RunConfig config = new RunConfig().sanitise();
		config.setEnabledTypes(EnumSet.of(PatchType.HERB));
		config.getDisabledPatches().add(Patch.CATHERBY_HERB);
		final List<PatchTimers.Group> groups = PatchTimers.groups(config, AccessSnapshot.UNKNOWN, p -> null, NOW);
		assertEquals(1, groups.size());
		assertEquals(PatchType.HERB, groups.get(0).getType());
		assertEquals(9, groups.get(0).getTotal());
		assertFalse(groups.get(0).getRows().stream().anyMatch(r -> r.getPatch() == Patch.CATHERBY_HERB));
		assertFalse(groups.get(0).getRows().stream().anyMatch(r -> r.getPatch().getType() == PatchType.TREE));
	}

	@Test
	public void duePatchesComeFirst()
	{
		final RunConfig config = new RunConfig().sanitise();
		config.setEnabledTypes(EnumSet.of(PatchType.TREE));
		final Map<Patch, PatchPrediction> live = new HashMap<>();
		live.put(Patch.LUMBRIDGE_TREE, growing(Patch.LUMBRIDGE_TREE, Crop.MAGIC, 3600));
		live.put(Patch.VARROCK_TREE, new PatchPrediction(Patch.VARROCK_TREE, Crop.MAGIC, PatchState.CHECK_HEALTH, 12,
			13, 0, NOW, 0, PatchPrediction.Source.THIS_PLUGIN));
		final List<PatchTimers.Group> groups = PatchTimers.groups(config, AccessSnapshot.UNKNOWN, live::get, NOW);
		assertEquals(1, groups.size());
		assertEquals(Patch.VARROCK_TREE, groups.get(0).getRows().get(0).getPatch());
		assertTrue(groups.get(0).getRows().get(0).isDue());
		assertEquals("check health", groups.get(0).getRows().get(0).getState());
		assertTrue(groups.get(0).getCompact().endsWith("due"));
		assertEquals("Falador Park", PatchTimers.groups(config, AccessSnapshot.UNKNOWN, p -> null, NOW)
			.get(0).getRows().stream().filter(r -> r.getPatch() == Patch.FALADOR_TREE).findFirst().get().getName());
	}

	@Test
	public void compactShowsTheSoonestTimeWhenNoneAreDue()
	{
		final RunConfig config = new RunConfig().sanitise();
		config.setEnabledTypes(EnumSet.of(PatchType.HERB));
		final Map<Patch, PatchPrediction> live = new HashMap<>();
		for (Patch patch : Patch.values())
		{
			if (patch.getType() == PatchType.HERB)
			{
				live.put(patch, growing(patch, Crop.RANARR, patch == Patch.CATHERBY_HERB ? 1800 : 7200));
			}
		}
		final List<PatchTimers.Group> groups = PatchTimers.groups(config, AccessSnapshot.UNKNOWN, live::get, NOW);
		assertEquals(1, groups.size());
		assertEquals(0, groups.get(0).getDue());
		assertEquals("30m", groups.get(0).getCompact());
	}

	@Test
	public void lockedPatchesStayOffTheList()
	{
		final RunConfig config = new RunConfig().sanitise();
		config.setEnabledTypes(EnumSet.of(PatchType.TREE));
		final Map<Skill, Integer> levels = new HashMap<>();
		levels.put(Skill.FARMING, 1);
		final AccessSnapshot access = new AccessSnapshot(true, Collections.emptyMap(), levels,
			Collections.emptySet(), Collections.emptySet(), null);
		final List<PatchTimers.Group> groups = PatchTimers.groups(config, access, p -> null, NOW);
		assertEquals(1, groups.size());
		assertFalse(groups.get(0).getRows().stream().anyMatch(r -> r.getPatch() == Patch.FARMING_GUILD_TREE));
		assertFalse(groups.get(0).getRows().stream().anyMatch(r -> r.getPatch() == Patch.NEMUS_RETREAT_TREE));
	}
}
