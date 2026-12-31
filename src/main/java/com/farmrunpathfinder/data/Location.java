package com.farmrunpathfinder.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.Getter;

/**
 * Places a run travels to. A location can hold several patches (SPEC 5.1); its patches are listed in
 * {@link Patch}. Distances (banks, walks between stops) are in {@link com.farmrunpathfinder.data.travel.TravelTimes}.
 */
@Getter
public enum Location
{
	LUMBRIDGE("Lumbridge"),
	VARROCK("Varrock"),
	FALADOR_PARK("Falador Park"),
	TAVERLEY("Taverley"),
	GNOME_STRONGHOLD("Gnome Stronghold"),
	FARMING_GUILD("Farming Guild"),
	HESPORI("Hespori"),
	NEMUS_RETREAT("Nemus Retreat"),
	TREE_GNOME_VILLAGE("Tree Gnome Village"),
	// Herb patch (north farm) and fruit tree (east beach) treated as one stop.
	CATHERBY("Catherby"),
	BRIMHAVEN("Brimhaven"),
	LLETYA("Lletya"),
	KASTORI("Kastori"),
	FALADOR_FARM("Falador farm (south)"),
	PORT_PHASMATYS("Port Phasmatys"),
	ARDOUGNE_FARM("Ardougne farm (north)"),
	HOSIDIUS("Hosidius"),
	TROLL_STRONGHOLD("Troll Stronghold"),
	HARMONY_ISLAND("Harmony Island"),
	WEISS("Weiss"),
	CIVITAS_ILLA_FORTIS("Civitas illa Fortis (Ortus Farm)"),
	// Allotments and hops (docs/plans/crop-types.md, Sprint 1a)
	PRIFDDINAS("Prifddinas"),
	LUMBRIDGE_HOPS("Lumbridge (north farm)"),
	SEERS_VILLAGE_HOPS("Seers' Village"),
	YANILLE_HOPS("Yanille"),
	ALDARIN_HOPS("Aldarin"),
	// Hardwoods and calquats
	FOSSIL_ISLAND("Fossil Island"),
	FOSSIL_ISLAND_UNDERWATER("Fossil Island (underwater)"),
	LOCUS_OASIS("Locus Oasis"),
	TAI_BWO_WANNAI("Tai Bwo Wannai"),
	GREAT_CONCH("Great Conch"),
	DRAYNOR_MANOR("Draynor Manor"),
	AUBURNVALE("Auburnvale"),
	CANIFIS("Canifis"),
	AL_KHARID("Al Kharid");

	private final String displayName;

	Location(String displayName)
	{
		this.displayName = displayName;
	}

	/** Farming Guild methods also reach Hespori. */
	public Location travelHub()
	{
		return this == HESPORI ? FARMING_GUILD : this;
	}

	/** The Farming Guild stop, or Hespori which is in the same guild. */
	public boolean atFarmingGuild()
	{
		return this == FARMING_GUILD || this == HESPORI;
	}

	public List<Patch> getPatches()
	{
		final List<Patch> patches = new ArrayList<>();
		for (Patch patch : Patch.values())
		{
			if (patch.getLocation() == this)
			{
				patches.add(patch);
			}
		}
		return Collections.unmodifiableList(patches);
	}
}
