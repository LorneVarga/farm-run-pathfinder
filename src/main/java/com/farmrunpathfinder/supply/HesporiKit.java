package com.farmrunpathfinder.supply;

import com.farmrunpathfinder.data.SupplyItems;
import com.farmrunpathfinder.data.travel.TravelItem;
import java.util.ArrayList;
import java.util.List;
import net.runelite.api.gameval.ItemID;

/**
 * Best owned melee kit for Hespori: slash weapon, spec, blowpipe or darts, armour up to oathplate, pots and food.
 */
final class HesporiKit
{
	final Integer slash;
	final Integer spec;
	final int[] ranged;
	final Integer head;
	final Integer cape;
	final Integer neck;
	final Integer body;
	final Integer legs;
	final Integer hands;
	final Integer feet;
	final Integer shield;
	final Integer ring;
	final boolean serp;
	final int[] combatPot;
	final int[] prayerPot;
	final int[] restorePot;
	final int[] rangingPot;
	final int[] poison;
	final int[] food;

	private HesporiKit(Holdings holdings)
	{
		slash = first(holdings, SupplyItems.HESPORI_SLASH);
		spec = first(holdings, SupplyItems.HESPORI_SPEC);
		ranged = firstGroup(holdings, SupplyItems.HESPORI_RANGED);
		serp = holdings.countAny(SupplyItems.SERPENTINE_HELMS) > 0;
		head = first(holdings, serp ? SupplyItems.SERPENTINE_HELMS : SupplyItems.HESPORI_HEAD);
		cape = first(holdings, SupplyItems.HESPORI_CAPE);
		neck = first(holdings, SupplyItems.HESPORI_NECK);
		body = first(holdings, SupplyItems.HESPORI_BODY);
		legs = first(holdings, SupplyItems.HESPORI_LEGS);
		hands = first(holdings, SupplyItems.HESPORI_HANDS);
		feet = first(holdings, SupplyItems.HESPORI_FEET);
		shield = first(holdings, SupplyItems.HESPORI_SHIELD);
		ring = first(holdings, SupplyItems.HESPORI_RING);
		combatPot = firstGroup(holdings, SupplyItems.HESPORI_COMBAT_POTS);
		prayerPot = firstGroup(holdings, SupplyItems.HESPORI_PRAYER_POTS);
		restorePot = firstGroup(holdings, SupplyItems.HESPORI_RESTORE_POTS);
		rangingPot = firstGroup(holdings, SupplyItems.HESPORI_RANGING_POTS);
		poison = serp ? null : firstGroup(holdings, SupplyItems.HESPORI_ANTIPOISON);
		food = firstGroup(holdings, SupplyItems.HESPORI_FOOD);
	}

	static HesporiKit pick(Holdings holdings)
	{
		return new HesporiKit(holdings);
	}

	List<Worn> worn()
	{
		final List<Worn> worn = new ArrayList<>();
		add(worn, slash, TravelItem.WearSlot.WEAPON);
		add(worn, head, TravelItem.WearSlot.HEAD);
		add(worn, cape, TravelItem.WearSlot.CAPE);
		add(worn, neck, TravelItem.WearSlot.NECK);
		add(worn, body, TravelItem.WearSlot.BODY);
		add(worn, legs, TravelItem.WearSlot.LEGS);
		add(worn, hands, TravelItem.WearSlot.HANDS);
		add(worn, feet, TravelItem.WearSlot.FEET);
		add(worn, shield, TravelItem.WearSlot.SHIELD);
		add(worn, ring, TravelItem.WearSlot.RING);
		return worn;
	}

	private static void add(List<Worn> worn, Integer id, TravelItem.WearSlot slot)
	{
		if (id != null)
		{
			worn.add(new Worn(id, slot));
		}
	}

	static Integer first(Holdings holdings, int[] ids)
	{
		for (int id : ids)
		{
			if (holdings.count(id) > 0)
			{
				return id;
			}
		}
		return null;
	}

	static int[] firstGroup(Holdings holdings, int[][] groups)
	{
		for (int[] group : groups)
		{
			if (holdings.countAny(group) > 0)
			{
				return group;
			}
		}
		return groups.length == 0 ? new int[]{ItemID.SHARK} : groups[groups.length - 1];
	}

	static final class Worn
	{
		final int id;
		final TravelItem.WearSlot slot;

		Worn(int id, TravelItem.WearSlot slot)
		{
			this.id = id;
			this.slot = slot;
		}
	}
}
