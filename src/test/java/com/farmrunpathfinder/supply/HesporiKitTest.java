package com.farmrunpathfinder.supply;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class HesporiKitTest
{
	@Test
	public void pickerTakesTheBestOwnedSlashAndSkipsPoisonWithASerp()
	{
		final Map<Integer, Integer> bank = new HashMap<>();
		bank.put(ItemID.RUNE_SCIMITAR, 1);
		bank.put(ItemID.ABYSSAL_WHIP, 1);
		bank.put(ItemID.DRAGON_DAGGER, 1);
		bank.put(ItemID.RUNE_DART, 50);
		bank.put(ItemID.SERPENTINE_HELM_CHARGED, 1);
		bank.put(ItemID.OATHPLATE_HELM, 1);
		final Map<Holdings.Source, Map<Integer, Integer>> items = new EnumMap<>(Holdings.Source.class);
		items.put(Holdings.Source.BANK, bank);
		final HesporiKit kit = HesporiKit.pick(new Holdings(items, Collections.emptyMap(), Collections.emptySet(),
			true, false));
		assertEquals(Integer.valueOf(ItemID.ABYSSAL_WHIP), kit.slash);
		assertEquals(Integer.valueOf(ItemID.DRAGON_DAGGER), kit.spec);
		assertEquals(ItemID.RUNE_DART, kit.ranged[0]);
		assertEquals(Integer.valueOf(ItemID.SERPENTINE_HELM_CHARGED), kit.head);
		assertTrue(kit.serp);
		assertNull(kit.poison);
	}

	@Test
	public void pickerPrefersOathplateWhenNoSerp()
	{
		final Map<Integer, Integer> bank = new HashMap<>();
		bank.put(ItemID.OATHPLATE_HELM, 1);
		bank.put(ItemID.RUNE_FULL_HELM, 1);
		bank.put(ItemID.SCYTHE_OF_VITUR, 1);
		bank.put(ItemID.TOXIC_BLOWPIPE_LOADED, 1);
		final Map<Holdings.Source, Map<Integer, Integer>> items = new EnumMap<>(Holdings.Source.class);
		items.put(Holdings.Source.BANK, bank);
		final HesporiKit kit = HesporiKit.pick(new Holdings(items, Collections.emptyMap(), Collections.emptySet(),
			true, false));
		assertEquals(Integer.valueOf(ItemID.SCYTHE_OF_VITUR), kit.slash);
		assertEquals(ItemID.TOXIC_BLOWPIPE_LOADED, kit.ranged[0]);
		assertEquals(Integer.valueOf(ItemID.OATHPLATE_HELM), kit.head);
	}

	@Test
	public void pickerTakesFireMaxCapeAndOrnamentTorture()
	{
		final Map<Integer, Integer> bank = new HashMap<>();
		bank.put(ItemID.SKILLCAPE_MAX_FIRECAPE, 1);
		bank.put(ItemID.ZENYTE_AMULET_ORNAMENT, 1);
		bank.put(ItemID.AMULET_OF_STRENGTH, 1);
		final Map<Holdings.Source, Map<Integer, Integer>> items = new EnumMap<>(Holdings.Source.class);
		items.put(Holdings.Source.BANK, bank);
		final HesporiKit kit = HesporiKit.pick(new Holdings(items, Collections.emptyMap(), Collections.emptySet(),
			true, false));
		assertEquals(Integer.valueOf(ItemID.SKILLCAPE_MAX_FIRECAPE), kit.cape);
		assertEquals(Integer.valueOf(ItemID.ZENYTE_AMULET_ORNAMENT), kit.neck);
	}

	@Test
	public void pickerSeesPotionsInPotionStorage()
	{
		final Map<Integer, Integer> stored = new HashMap<>();
		stored.put(ItemID._4DOSE2COMBAT, 3);
		stored.put(ItemID._4DOSEPRAYERRESTORE, 4);
		stored.put(ItemID._4DOSE2RESTORE, 2);
		stored.put(ItemID._4DOSERANGERSPOTION, 1);
		stored.put(ItemID.EXTENDED_ANTIVENOM_4, 1);
		final Map<Holdings.Source, Map<Integer, Integer>> items = new EnumMap<>(Holdings.Source.class);
		items.put(Holdings.Source.POTION_STORAGE, stored);
		final Holdings held = new Holdings(items, Collections.emptyMap(), Collections.emptySet(), true, false);
		final HesporiKit kit = HesporiKit.pick(held);
		assertEquals(ItemID._4DOSE2COMBAT, kit.combatPot[0]);
		assertEquals(ItemID._4DOSEPRAYERRESTORE, kit.prayerPot[0]);
		assertEquals(ItemID._4DOSE2RESTORE, kit.restorePot[0]);
		assertEquals(ItemID._4DOSERANGERSPOTION, kit.rangingPot[0]);
		assertEquals(ItemID.EXTENDED_ANTIVENOM_4, kit.poison[0]);
	}
}
