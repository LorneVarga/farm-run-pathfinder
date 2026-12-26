package com.farmrunpathfinder.data;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Run types. New patch types (hardwood, calquat, ...) are added here, together with their patches, crops and a
 * decoder table, without changing the rest of the data model.
 */
@Getter
@RequiredArgsConstructor
public enum PatchType
{
	TREE("Tree", "Trees", true, true),
	FRUIT_TREE("Fruit tree", "Fruit trees", true, true),
	HERB("Herb", "Herbs", false, false),
	// Sprint 1a (docs/plans/crop-types.md)
	ALLOTMENT("Allotment", "Allotments", true, false),
	FLOWER("Flower", "Flowers", false, false),
	HOPS("Hops", "Hops", true, false),
	HARDWOOD("Hardwood tree", "Hardwood trees", true, true),
	CALQUAT("Calquat", "Calquats", true, true),
	SEAWEED("Seaweed", "Seaweed", true, false),
	CELASTRUS("Celastrus", "Celastrus", true, true);

	private final String displayName;
	private final String pluralName;
	/** Gardeners can protect this patch type for a payment (where the patch has a gardener). */
	private final boolean protectable;
	/** A grown crop waits for "Check-health" before it can be harvested (trees). */
	private final boolean healthChecked;

	/** Its fruit is picked from the grown tree before it's cleared. */
	public boolean bearsFruit()
	{
		return this == FRUIT_TREE || this == CALQUAT;
	}

	/** Bark (or fruit) is picked from the grown tree before it's chopped. */
	public boolean harvestsBeforeClear()
	{
		return bearsFruit() || this == CELASTRUS;
	}

	/** The run types every player had before more were added; new players start with only these ticked. */
	public static boolean isOriginal(PatchType type)
	{
		return type == TREE || type == FRUIT_TREE || type == HERB;
	}
}
