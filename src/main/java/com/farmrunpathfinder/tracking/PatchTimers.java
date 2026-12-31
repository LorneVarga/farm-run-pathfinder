package com.farmrunpathfinder.tracking;

import com.farmrunpathfinder.access.AccessSnapshot;
import com.farmrunpathfinder.data.Crop;
import com.farmrunpathfinder.data.Location;
import com.farmrunpathfinder.data.Patch;
import com.farmrunpathfinder.data.PatchType;
import com.farmrunpathfinder.route.RunSelector;
import com.farmrunpathfinder.settings.RunConfig;
import com.farmrunpathfinder.supply.FlowerProtection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import lombok.Value;
import net.runelite.api.Skill;

/**
 * Patch timer groups for the sidebar and the overlay: ticked, usable patches of each ticked type,
 * due ones first.
 */
public final class PatchTimers
{
	private PatchTimers()
	{
	}

	@Value
	public static class Row
	{
		Patch patch;
		PatchPrediction prediction;
		String name;
		String described;
		String state;
		boolean due;
		boolean protecting;
	}

	@Value
	public static class Group
	{
		PatchType type;
		String title;
		int due;
		int total;
		String compact;
		List<Row> rows;
	}

	public static List<Group> groups(RunConfig config, AccessSnapshot access,
		Function<Patch, PatchPrediction> predictions, long now)
	{
		final List<Group> groups = new ArrayList<>();
		for (PatchType type : PatchType.values())
		{
			if (!config.getEnabledTypes().contains(type))
			{
				continue;
			}
			final List<Patch> patches = new ArrayList<>();
			final Map<Patch, PatchPrediction> live = new EnumMap<>(Patch.class);
			for (Patch patch : Patch.values())
			{
				if (patch.getType() == type && config.isPatchSelected(patch) && access.missingFor(patch).isEmpty())
				{
					patches.add(patch);
					live.put(patch, predictions.apply(patch));
				}
			}
			if (patches.isEmpty())
			{
				continue;
			}
			final int farming = access.isKnown() ? access.level(Skill.FARMING) : 99;
			final Crop allotmentCrop = config.cropFor(PatchType.ALLOTMENT, farming);
			final Set<Patch> protecting = EnumSet.noneOf(Patch.class);
			final Set<Patch> duePatches = EnumSet.noneOf(Patch.class);
			for (Patch patch : patches)
			{
				final boolean keeps = FlowerProtection.isProtecting(patch, config, access);
				if (keeps)
				{
					protecting.add(patch);
				}
				if (keeps ? FlowerProtection.isDue(live.get(patch), allotmentCrop)
					: RunSelector.isDue(live.get(patch)))
				{
					duePatches.add(patch);
				}
			}
			patches.sort(Comparator.comparingLong(p -> duePatches.contains(p) || live.get(p) == null
				? Long.MIN_VALUE : live.get(p).getDoneAt()));
			final List<Row> rows = new ArrayList<>();
			int due = 0;
			for (Patch patch : patches)
			{
				final boolean isDue = duePatches.contains(patch);
				if (isDue)
				{
					due++;
				}
				final PatchPrediction prediction = live.get(patch);
				final boolean keeps = protecting.contains(patch);
				final String described = keeps && !isDue && prediction != null && prediction.getCrop() != null
					? prediction.getCrop().getDisplayName() + " - protecting the allotments"
					: PatchStatusText.describe(prediction, now);
				final int dash = described.indexOf(" - ");
				final String state = dash >= 0 ? described.substring(dash + 3) : described;
				rows.add(new Row(patch, prediction, timerName(patch), described, state, isDue, keeps));
			}
			groups.add(new Group(type, type.getPluralName(), due, patches.size(),
				compact(due, patches.size(), rows, now), Collections.unmodifiableList(rows)));
		}
		return Collections.unmodifiableList(groups);
	}

	static String compact(int due, int total, List<Row> rows, long now)
	{
		if (due > 0)
		{
			return due == total ? "due" : due + " due";
		}
		long soonest = Long.MAX_VALUE;
		String fallback = "";
		for (Row row : rows)
		{
			final PatchPrediction prediction = row.getPrediction();
			if (prediction != null && prediction.getDoneAt() > now)
			{
				soonest = Math.min(soonest, prediction.getDoneAt());
			}
			if (fallback.isEmpty())
			{
				fallback = row.getState();
			}
		}
		return soonest == Long.MAX_VALUE ? fallback : PatchStatusText.duration(soonest - now);
	}

	static String timerName(Patch patch)
	{
		final String part = patch.getPartInitials();
		return shortLocation(patch.getLocation()) + (part.isEmpty() ? "" : " " + part);
	}

	private static String shortLocation(Location location)
	{
		switch (location)
		{
			case FALADOR_FARM:
				return "Falador";
			case ARDOUGNE_FARM:
				return "Ardougne";
			case CIVITAS_ILLA_FORTIS:
				return "Civitas";
			default:
				return location.getDisplayName();
		}
	}
}
