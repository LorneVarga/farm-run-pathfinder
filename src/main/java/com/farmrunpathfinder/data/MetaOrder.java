package com.farmrunpathfinder.data;

import static com.farmrunpathfinder.data.Location.ALDARIN_HOPS;
import static com.farmrunpathfinder.data.Location.ARDOUGNE_FARM;
import static com.farmrunpathfinder.data.Location.BRIMHAVEN;
import static com.farmrunpathfinder.data.Location.CATHERBY;
import static com.farmrunpathfinder.data.Location.CIVITAS_ILLA_FORTIS;
import static com.farmrunpathfinder.data.Location.FALADOR_FARM;
import static com.farmrunpathfinder.data.Location.FALADOR_PARK;
import static com.farmrunpathfinder.data.Location.FARMING_GUILD;
import static com.farmrunpathfinder.data.Location.GNOME_STRONGHOLD;
import static com.farmrunpathfinder.data.Location.HARMONY_ISLAND;
import static com.farmrunpathfinder.data.Location.HOSIDIUS;
import static com.farmrunpathfinder.data.Location.KASTORI;
import static com.farmrunpathfinder.data.Location.LLETYA;
import static com.farmrunpathfinder.data.Location.LUMBRIDGE;
import static com.farmrunpathfinder.data.Location.LUMBRIDGE_HOPS;
import static com.farmrunpathfinder.data.Location.NEMUS_RETREAT;
import static com.farmrunpathfinder.data.Location.PORT_PHASMATYS;
import static com.farmrunpathfinder.data.Location.PRIFDDINAS;
import static com.farmrunpathfinder.data.Location.SEERS_VILLAGE_HOPS;
import static com.farmrunpathfinder.data.Location.TAVERLEY;
import static com.farmrunpathfinder.data.Location.TREE_GNOME_VILLAGE;
import static com.farmrunpathfinder.data.Location.TROLL_STRONGHOLD;
import static com.farmrunpathfinder.data.Location.VARROCK;
import static com.farmrunpathfinder.data.Location.WEISS;
import static com.farmrunpathfinder.data.Location.YANILLE_HOPS;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The OSRS Wiki "Farming runs" orders for each run type (SPEC 8.5), used by Meta route mode.
 */
public final class MetaOrder
{
	private static final List<Location> TREE = Collections.unmodifiableList(Arrays.asList(
		LUMBRIDGE, VARROCK, FALADOR_PARK, TAVERLEY, GNOME_STRONGHOLD, FARMING_GUILD, NEMUS_RETREAT));

	private static final List<Location> FRUIT_TREE = Collections.unmodifiableList(Arrays.asList(
		GNOME_STRONGHOLD, TREE_GNOME_VILLAGE, CATHERBY, FARMING_GUILD, LLETYA, BRIMHAVEN, KASTORI));

	private static final List<Location> HERB = Collections.unmodifiableList(Arrays.asList(
		FALADOR_FARM, PORT_PHASMATYS, ARDOUGNE_FARM, CATHERBY, HOSIDIUS, FARMING_GUILD, CIVITAS_ILLA_FORTIS,
		TROLL_STRONGHOLD, WEISS, HARMONY_ISLAND));

	// Allotments and flowers sit by the herb patches, so they follow the herb order; hops go round from Lumbridge
	private static final List<Location> ALLOTMENT = Collections.unmodifiableList(Arrays.asList(
		FALADOR_FARM, PORT_PHASMATYS, ARDOUGNE_FARM, CATHERBY, HOSIDIUS, FARMING_GUILD, CIVITAS_ILLA_FORTIS, HARMONY_ISLAND,
		PRIFDDINAS));

	private static final List<Location> FLOWER = Collections.unmodifiableList(Arrays.asList(
		FALADOR_FARM, PORT_PHASMATYS, ARDOUGNE_FARM, CATHERBY, HOSIDIUS, FARMING_GUILD, CIVITAS_ILLA_FORTIS, KASTORI,
		PRIFDDINAS));

	private static final List<Location> HOPS = Collections.unmodifiableList(Arrays.asList(
		LUMBRIDGE_HOPS, SEERS_VILLAGE_HOPS, YANILLE_HOPS, ALDARIN_HOPS));

	private static final List<Location> HARDWOOD = Collections.unmodifiableList(Arrays.asList(Location.FOSSIL_ISLAND,
		Location.LOCUS_OASIS));

	private static final List<Location> CALQUAT = Collections.unmodifiableList(
		Arrays.asList(Location.TAI_BWO_WANNAI, KASTORI, Location.GREAT_CONCH));

	private static final List<Location> SEAWEED = Collections.unmodifiableList(
		Collections.singletonList(Location.FOSSIL_ISLAND_UNDERWATER));

	private static final List<Location> CELASTRUS = Collections.unmodifiableList(
		Collections.singletonList(Location.FARMING_GUILD));

	private static final List<Location> REDWOOD = Collections.unmodifiableList(
		Collections.singletonList(Location.FARMING_GUILD));

	private static final List<Location> BELLADONNA = Collections.unmodifiableList(
		Arrays.asList(Location.DRAYNOR_MANOR, Location.AUBURNVALE));

	private static final List<Location> MUSHROOM = Collections.unmodifiableList(
		Collections.singletonList(Location.CANIFIS));

	private static final List<Location> CACTUS = Collections.unmodifiableList(
		Arrays.asList(Location.AL_KHARID, Location.FARMING_GUILD));

	private static final List<Location> HESPORI = Collections.unmodifiableList(
		Collections.singletonList(Location.HESPORI));

	private static final List<Location> ANIMA = Collections.unmodifiableList(
		Collections.singletonList(Location.HESPORI));

	private MetaOrder()
	{
	}

	/**
	 * The tree, fruit tree and herb orders merged into one: each location appears once, at its first
	 * position (SPEC 8.5).
	 */
	public static List<Location> combined()
	{
		final Set<Location> merged = new LinkedHashSet<>();
		for (PatchType type : PatchType.values())
		{
			merged.addAll(forType(type));
		}
		// Seaweed harvest needs free slots and there is no leprechaun underwater, so it goes last
		final List<Location> order = new ArrayList<>(merged);
		if (order.remove(Location.FOSSIL_ISLAND_UNDERWATER))
		{
			order.add(Location.FOSSIL_ISLAND_UNDERWATER);
		}
		return Collections.unmodifiableList(order);
	}

	public static List<Location> forType(PatchType type)
	{
		switch (type)
		{
			case TREE:
				return TREE;
			case FRUIT_TREE:
				return FRUIT_TREE;
			case HERB:
				return HERB;
			case ALLOTMENT:
				return ALLOTMENT;
			case FLOWER:
				return FLOWER;
			case HOPS:
				return HOPS;
			case HARDWOOD:
				return HARDWOOD;
			case CALQUAT:
				return CALQUAT;
			case SEAWEED:
				return SEAWEED;
			case CELASTRUS:
				return CELASTRUS;
			case REDWOOD:
				return REDWOOD;
			case BELLADONNA:
				return BELLADONNA;
			case MUSHROOM:
				return MUSHROOM;
			case CACTUS:
				return CACTUS;
			case HESPORI:
				return HESPORI;
			case ANIMA:
				return ANIMA;
			default:
				throw new IllegalArgumentException("No meta order for " + type);
		}
	}
}
