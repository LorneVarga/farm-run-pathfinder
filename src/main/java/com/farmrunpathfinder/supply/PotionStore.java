package com.farmrunpathfinder.supply;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntUnaryOperator;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EnumID;
import net.runelite.api.GameState;
import net.runelite.api.ScriptID;

/**
 * Bank potion storage: doses live in varps, not in the bank container. Read with the game's own
 * potion-store scripts (same source Quest Helper uses).
 */
final class PotionStore
{
	private PotionStore()
	{
	}

	static Map<Integer, Integer> read(Client client)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return Collections.emptyMap();
		}
		final EnumComposition potions = client.getEnum(EnumID.POTIONSTORE_POTIONS);
		if (potions == null || potions.getIntVals() == null)
		{
			return Collections.emptyMap();
		}
		final Map<Integer, Integer> counts = new HashMap<>();
		for (int potionEnumId : potions.getIntVals())
		{
			if (potionEnumId <= 0)
			{
				continue;
			}
			final EnumComposition potion = client.getEnum(potionEnumId);
			if (potion == null)
			{
				continue;
			}
			client.runScript(ScriptID.POTIONSTORE_DOSES, potionEnumId);
			if (client.getIntStackSize() <= 0)
			{
				continue;
			}
			addDoses(counts, client.getIntStack()[0], potion::getIntValue);
		}
		return counts;
	}

	/** Turns a dose total into 4-, 3-, 2- and 1-dose potions, largest first. */
	static void addDoses(Map<Integer, Integer> counts, int doses, IntUnaryOperator itemForDose)
	{
		for (int dose = 4; dose >= 1 && doses > 0; dose--)
		{
			final int id = itemForDose.applyAsInt(dose);
			if (id <= 0 || doses < dose)
			{
				continue;
			}
			final int n = doses / dose;
			counts.merge(id, n, Integer::sum);
			doses -= n * dose;
		}
	}
}
