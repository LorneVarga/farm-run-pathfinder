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
	CELASTRUS("Celastrus", "Celastrus", true, true),
	REDWOOD("Redwood", "Redwoods", true, true),
	BELLADONNA("Belladonna", "Belladonna", false, false),
	MUSHROOM("Mushroom", "Mushrooms", false, false),
	// Planted with a dibber (isHealthChecked stays false so Crop.isSeed is true); grown cacti still need Check-health
	CACTUS("Cactus", "Cacti", true, false),
	HESPORI("Hespori", "Hespori", false, false),
	ANIMA("Anima", "Anima", false, false);

	private final String displayName;
	private final String pluralName;
	/** Gardeners can protect this patch type for a payment (where the patch has a gardener). */
	private final boolean protectable;
	/** A grown crop waits for "Check-health" before it can be harvested (trees). */
	private final boolean healthChecked;

	/** Grown crop needs Check-health (trees and cacti). Cacti stay plantable with a dibber. */
	public boolean needsHealthCheck()
	{
		return healthChecked || this == CACTUS;
	}

	/** Its fruit is picked from the grown tree before it's cleared. */
	public boolean bearsFruit()
	{
		return this == FRUIT_TREE || this == CALQUAT;
	}

	/** Bark, fruit or cactus spines are picked from the grown plant before it's cleared. */
	public boolean harvestsBeforeClear()
	{
		return bearsFruit() || this == CELASTRUS || this == CACTUS;
	}

	/** Cured with plant cure, not pruned with secateurs. */
	public boolean isCured()
	{
		return !healthChecked;
	}

	/** The run types every player had before more were added; new players start with only these ticked. */
	public static boolean isOriginal(PatchType type)
	{
		return type == TREE || type == FRUIT_TREE || type == HERB;
	}
}
