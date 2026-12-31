package com.farmrunpathfinder.data.travel;

import static com.farmrunpathfinder.data.PatchType.ALLOTMENT;
import static com.farmrunpathfinder.data.PatchType.BELLADONNA;
import static com.farmrunpathfinder.data.PatchType.ANIMA;
import static com.farmrunpathfinder.data.PatchType.CACTUS;
import static com.farmrunpathfinder.data.PatchType.CALQUAT;
import static com.farmrunpathfinder.data.PatchType.CELASTRUS;
import static com.farmrunpathfinder.data.PatchType.FLOWER;
import static com.farmrunpathfinder.data.PatchType.FRUIT_TREE;
import static com.farmrunpathfinder.data.PatchType.HARDWOOD;
import static com.farmrunpathfinder.data.PatchType.HERB;
import static com.farmrunpathfinder.data.PatchType.HESPORI;
import static com.farmrunpathfinder.data.PatchType.HOPS;
import static com.farmrunpathfinder.data.PatchType.MUSHROOM;
import static com.farmrunpathfinder.data.PatchType.REDWOOD;
import static com.farmrunpathfinder.data.PatchType.SEAWEED;
import static com.farmrunpathfinder.data.PatchType.TREE;
import com.farmrunpathfinder.data.AchievementDiary;
import com.farmrunpathfinder.data.Location;
import com.farmrunpathfinder.data.PatchType;
import com.farmrunpathfinder.data.Requirement;
import com.farmrunpathfinder.data.Unlock;
import com.farmrunpathfinder.data.poh.HousePortal;
import com.farmrunpathfinder.data.poh.JewelleryBoxTier;
import com.farmrunpathfinder.data.poh.PortalNexus;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;

/**
 * Ways to reach each location (SPEC 8.2). How far each one lands from the patch is in {@link TravelTimes}.
 * "Primary" marks the wiki's first choice for that run type.
 *
 * <p>Gnome gliders, charter ships, the Lovakengj minecart and similar transports that must be boarded
 * somewhere specific are not planned.
 */
@Getter
public enum TravelMethod
{
	// Lumbridge
	LUMBRIDGE_TELEPORT(spell(Location.LUMBRIDGE, Spell.LUMBRIDGE_TELEPORT).primaryFor(TREE)),
	LUMBRIDGE_HOME_TELEPORT(spell(Location.LUMBRIDGE, Spell.LUMBRIDGE_HOME_TELEPORT)
		.note("Free, but slow to cast")),
	DIARY_CAPE_LUMBRIDGE(item(Location.LUMBRIDGE, "Achievement diary cape (Hatius Cosaintus)",
		TravelKind.CAPE, TravelItem.ACHIEVEMENT_DIARY_CAPE)),

	// Varrock
	VARROCK_TELEPORT(spell(Location.VARROCK, Spell.VARROCK_TELEPORT).primaryFor(TREE)),
	DIARY_CAPE_VARROCK(item(Location.VARROCK, "Achievement diary cape (Toby)",
		TravelKind.CAPE, TravelItem.ACHIEVEMENT_DIARY_CAPE)),
	SKILLS_NECKLACE_COOKS_GUILD(item(Location.VARROCK, "Skills necklace (Cooks' Guild)",
		TravelKind.JEWELLERY, TravelItem.SKILLS_NECKLACE).jewelleryBox(JewelleryBoxTier.FANCY)),
	RING_OF_WEALTH_GRAND_EXCHANGE(item(Location.VARROCK, "Ring of wealth (Grand Exchange)",
		TravelKind.JEWELLERY, TravelItem.RING_OF_WEALTH).jewelleryBox(JewelleryBoxTier.ORNATE)),
	SPIRIT_TREE_GRAND_EXCHANGE(spiritTree(Location.VARROCK, "Spirit tree (Grand Exchange)")),

	// Falador Park
	RING_OF_WEALTH_FALADOR_PARK(item(Location.FALADOR_PARK, "Ring of wealth (Falador Park)",
		TravelKind.JEWELLERY, TravelItem.RING_OF_WEALTH).jewelleryBox(JewelleryBoxTier.ORNATE).primaryFor(TREE)),
	FALADOR_TELEPORT_TO_PARK(spell(Location.FALADOR_PARK, Spell.FALADOR_TELEPORT)),
	SKILLS_NECKLACE_MINING_GUILD(item(Location.FALADOR_PARK, "Skills necklace (Mining Guild)",
		TravelKind.JEWELLERY, TravelItem.SKILLS_NECKLACE).jewelleryBox(JewelleryBoxTier.FANCY)
		// Lands underground in the Mining Guild
		.then(JourneyStep.exit("Climb-up the ladder out of the Mining Guild", "up the Mining Guild ladder",
			new WorldPoint(3020, 9739, 0)))),

	// Taverley
	HOUSE_PORTAL_TAVERLEY(housePortal(Location.TAVERLEY, HousePortal.TAVERLEY).primaryFor(TREE).then(JourneyStep.LEAVE_HOUSE)),
	TAVERLEY_TABLET(item(Location.TAVERLEY, "Taverley teleport tablet",
		TravelKind.TABLET, TravelItem.TAVERLEY_TABLET).primaryFor(TREE)),
	CONSTRUCTION_CAPE_TAVERLEY(item(Location.TAVERLEY, "Construction cape or max cape (Taverley)",
		TravelKind.CAPE, TravelItem.CONSTRUCTION_CAPE)),
	FALADOR_TELEPORT_TO_TAVERLEY(spell(Location.TAVERLEY, Spell.FALADOR_TELEPORT)
		.then(JourneyStep.shortcut(66, "Leave Falador by the north gate and Climb-up the rocks into Taverley",
			"Leave Falador by the north gate and go round to Taverley's gate", "rocks or gate into Taverley"))),
	// From the Grand Tree's basket after the Gnome Stronghold stop (elzerma): 6 tiles from the fruit tree, lands 16 from
	// the tree patch; one normal log a flight
	HOT_AIR_BALLOON_TAVERLEY(balloon(Location.TAVERLEY, "Hot air balloon from the Grand Tree")),
	GAMES_NECKLACE_BURTHORPE(item(Location.TAVERLEY, "Games necklace (Burthorpe)",
		TravelKind.JEWELLERY, TravelItem.GAMES_NECKLACE).jewelleryBox(JewelleryBoxTier.BASIC)),
	COMBAT_BRACELET_WARRIORS_GUILD(item(Location.TAVERLEY, "Combat bracelet (Warriors' Guild)",
		TravelKind.JEWELLERY, TravelItem.COMBAT_BRACELET).jewelleryBox(JewelleryBoxTier.FANCY)),

	// Gnome Stronghold (tree + fruit tree)
	SLAYER_RING_STRONGHOLD_CAVE(item(Location.GNOME_STRONGHOLD, "Slayer ring (Stronghold Slayer Cave)",
		TravelKind.JEWELLERY, TravelItem.SLAYER_RING).primaryFor(TREE)),
	SPIRIT_TREE_GNOME_STRONGHOLD(spiritTree(Location.GNOME_STRONGHOLD, "Spirit tree (Gnome Stronghold)")
		.primaryFor(FRUIT_TREE)),
	ROYAL_SEED_POD(item(Location.GNOME_STRONGHOLD, "Royal seed pod", TravelKind.ITEM, TravelItem.ROYAL_SEED_POD)),

	// Farming Guild (tree, herb, fruit tree)
	FARMING_CAPE(item(Location.FARMING_GUILD, "Farming cape", TravelKind.CAPE, TravelItem.FARMING_CAPE)
		.primaryFor(TREE, FRUIT_TREE, HERB, ALLOTMENT, FLOWER, CELASTRUS, REDWOOD, CACTUS, HESPORI, ANIMA)),
	SKILLS_NECKLACE_FARMING_GUILD(item(Location.FARMING_GUILD, "Skills necklace (Farming Guild)",
		TravelKind.JEWELLERY, TravelItem.SKILLS_NECKLACE).jewelleryBox(JewelleryBoxTier.FANCY)
		.primaryFor(TREE, FRUIT_TREE, HERB, ALLOTMENT, FLOWER, CELASTRUS, REDWOOD, CACTUS, HESPORI, ANIMA).note("Lands inside the guild with 45 Farming")),
	MAX_CAPE_FARMING_GUILD(item(Location.FARMING_GUILD, "Max cape (Farming Guild)",
		TravelKind.CAPE, TravelItem.MAX_CAPE)),
	SPIRIT_TREE_FARMING_GUILD(spiritTree(Location.FARMING_GUILD, "Spirit tree (Farming Guild)")
		.requires(Requirement.unlock(Unlock.SPIRIT_TREE_FARMING_GUILD))),
	FAIRY_RING_CIR(fairyRing(Location.FARMING_GUILD, "CIR")),
	BATTLEFRONT_TELEPORT(spell(Location.FARMING_GUILD, Spell.BATTLEFRONT_TELEPORT)
		.nexus(PortalNexus.Destination.BATTLEFRONT)),
	RADAS_BLESSING_MOUNT_KARUULM(item(Location.FARMING_GUILD, "Rada's blessing (Mount Karuulm)",
		TravelKind.DIARY_ITEM, TravelItem.RADAS_BLESSING)
		.then(JourneyStep.way("Climb down Mount Karuulm and head south-west to the guild", "down the mountain"))),

	// Nemus Retreat
	PENDANT_OF_ATES_NEMUS_RETREAT(item(Location.NEMUS_RETREAT, "Pendant of Ates (Nemus Retreat)",
		TravelKind.ITEM, TravelItem.PENDANT_OF_ATES)
		.requires(Requirement.unlock(Unlock.ATES_STATUE_NEMUS_RETREAT)).primaryFor(TREE)),
	QUETZAL_AUBURNVALE(quetzal(Location.NEMUS_RETREAT, "Quetzal whistle (Auburnvale)")
		.then(JourneyStep.shortcut(33, "Go through the tunnel in the north wall next to the patch",
			"Walk round to the camp entrance", "into the camp"))),
	FAIRY_RING_AIS(fairyRing(Location.NEMUS_RETREAT, "AIS")
		.requires(Requirement.skill(Skill.AGILITY, 36)).note("Stepping stones (36 Agility) and broken wall (24)")
		.then(JourneyStep.way("Cross the stepping stones (36 Agility) and the broken wall (24 Agility) into the camp",
			"stepping stones and wall"))),

	// Tree Gnome Village
	SPIRIT_TREE_TREE_GNOME_VILLAGE(spiritTree(Location.TREE_GNOME_VILLAGE, "Spirit tree (Tree Gnome Village)")
		.primaryFor(FRUIT_TREE).note("Lands in the village; follow Elkoy out of the maze to the patch")
		// Lands in the middle of the hedge maze; Elkoy leads the way out (Tree Gnome Village started)
		.then(JourneyStep.ride("Elkoy", "Find Elkoy in the village and pick Follow: he leads you out of the maze",
			"follow Elkoy out of the maze", null))),
	FAIRY_RING_CIQ(fairyRing(Location.TREE_GNOME_VILLAGE, "CIQ")),

	// Catherby (herb + fruit tree)
	CAMELOT_TELEPORT(spell(Location.CATHERBY, Spell.CAMELOT_TELEPORT).primaryFor(FRUIT_TREE)),
	CATHERBY_TELEPORT(spell(Location.CATHERBY, Spell.CATHERBY_TELEPORT)
		.nexus(PortalNexus.Destination.CATHERBY).primaryFor(HERB, ALLOTMENT, FLOWER)),

	// Brimhaven
	HOUSE_PORTAL_BRIMHAVEN(housePortal(Location.BRIMHAVEN, HousePortal.BRIMHAVEN).primaryFor(FRUIT_TREE).then(JourneyStep.LEAVE_HOUSE)),
	BRIMHAVEN_TABLET(item(Location.BRIMHAVEN, "Brimhaven teleport tablet",
		TravelKind.TABLET, TravelItem.BRIMHAVEN_TABLET).primaryFor(FRUIT_TREE)),
	CONSTRUCTION_CAPE_BRIMHAVEN(item(Location.BRIMHAVEN, "Construction cape or max cape (Brimhaven)",
		TravelKind.CAPE, TravelItem.CONSTRUCTION_CAPE)),
	SPIRIT_TREE_BRIMHAVEN(spiritTree(Location.BRIMHAVEN, "Spirit tree (Brimhaven)")
		.requires(Requirement.unlock(Unlock.SPIRIT_TREE_BRIMHAVEN))),
	ARDOUGNE_TELEPORT_AND_BOAT(spell(Location.BRIMHAVEN, Spell.ARDOUGNE_TELEPORT)
		.coins(30).note("Then the boat from Ardougne docks")
		// The boat leaves from 2683, 3271 (Shortest Path's data); the line goes to Captain Barnaby once he's loaded
		.then(JourneyStep.ride("Captain Barnaby", "Go to Captain Barnaby at the Ardougne docks and Pay-fare to "
			+ "Brimhaven (30 coins)", "boat from the Ardougne docks", new WorldPoint(2683, 3271, 0)))),
	GLORY_KARAMJA(item(Location.BRIMHAVEN, "Amulet of glory (Karamja)",
		TravelKind.JEWELLERY, TravelItem.AMULET_OF_GLORY).jewelleryBox(JewelleryBoxTier.ORNATE)),

	// Lletya
	TELEPORT_CRYSTAL_LLETYA(item(Location.LLETYA, "Teleport crystal (Lletya)",
		TravelKind.ITEM, TravelItem.TELEPORT_CRYSTAL).primaryFor(FRUIT_TREE)),

	// Kastori
	QUETZAL_KASTORI(quetzal(Location.KASTORI, "Quetzal whistle (Kastori)")
		.requires(Requirement.unlock(Unlock.QUETZAL_KASTORI)).primaryFor(FRUIT_TREE, FLOWER, CALQUAT)),
	PENDANT_OF_ATES_NORTH_KASTORI(item(Location.KASTORI, "Pendant of Ates (North of Kastori)",
		TravelKind.ITEM, TravelItem.PENDANT_OF_ATES).requires(Requirement.unlock(Unlock.ATES_STATUE_NORTH_KASTORI))),

	// Falador farm (herb)
	EXPLORERS_RING_CABBAGE_PATCH(item(Location.FALADOR_FARM, "Explorer's ring (cabbage patch)",
		TravelKind.DIARY_ITEM, TravelItem.EXPLORERS_RING).primaryFor(HERB, ALLOTMENT, FLOWER).note("Ring 2: 3 uses per day")),
	DRAYNOR_MANOR_TELEPORT(spell(Location.FALADOR_FARM, Spell.DRAYNOR_MANOR_TELEPORT)
		.nexus(PortalNexus.Destination.DRAYNOR_MANOR)
		.then(JourneyStep.way("Leave the manor grounds by the south gate", "out of the manor grounds"))),
	SPIRIT_TREE_PORT_SARIM(spiritTree(Location.FALADOR_FARM, "Spirit tree (Port Sarim)")
		.requires(Requirement.unlock(Unlock.SPIRIT_TREE_PORT_SARIM))),
	GLORY_DRAYNOR(item(Location.FALADOR_FARM, "Amulet of glory (Draynor Village)",
		TravelKind.JEWELLERY, TravelItem.AMULET_OF_GLORY).jewelleryBox(JewelleryBoxTier.ORNATE)),
	FALADOR_TELEPORT_TO_FARM(spell(Location.FALADOR_FARM, Spell.FALADOR_TELEPORT)),

	// Port Phasmatys (herb)
	FAIRY_RING_ALQ(fairyRing(Location.PORT_PHASMATYS, "ALQ").primaryFor(HERB, ALLOTMENT, FLOWER)),
	ECTOPHIAL(item(Location.PORT_PHASMATYS, "Ectophial", TravelKind.ITEM, TravelItem.ECTOPHIAL)),
	FENKENSTRAINS_CASTLE_TELEPORT(spell(Location.PORT_PHASMATYS, Spell.FENKENSTRAINS_CASTLE_TELEPORT)
		.nexus(PortalNexus.Destination.FENKENSTRAINS_CASTLE)),
	KHARYRLL_TELEPORT(spell(Location.PORT_PHASMATYS, Spell.KHARYRLL_TELEPORT)
		.nexus(PortalNexus.Destination.KHARYRLL)),

	// Ardougne farm (herb)
	ARDOUGNE_CLOAK_FARM(item(Location.ARDOUGNE_FARM, "Ardougne cloak or max cape (farm)",
		TravelKind.DIARY_ITEM, TravelItem.ARDOUGNE_CLOAK).primaryFor(HERB, ALLOTMENT, FLOWER)
		.note("Cloak 2: 3 uses per day, cloak 3: 5, cloak 4 and Ardougne max cape: unlimited")),
	SKILLS_NECKLACE_FISHING_GUILD(item(Location.ARDOUGNE_FARM, "Skills necklace (Fishing Guild)",
		TravelKind.JEWELLERY, TravelItem.SKILLS_NECKLACE).jewelleryBox(JewelleryBoxTier.FANCY)),
	MAX_CAPE_FISHING_GUILD(item(Location.ARDOUGNE_FARM, "Max cape (Fishing Guild)",
		TravelKind.CAPE, TravelItem.MAX_CAPE)),
	FISHING_GUILD_TELEPORT(spell(Location.ARDOUGNE_FARM, Spell.FISHING_GUILD_TELEPORT)
		.nexus(PortalNexus.Destination.FISHING_GUILD)),
	COMBAT_BRACELET_RANGING_GUILD(item(Location.ARDOUGNE_FARM, "Combat bracelet (Ranging Guild)",
		TravelKind.JEWELLERY, TravelItem.COMBAT_BRACELET).jewelleryBox(JewelleryBoxTier.FANCY)),
	FAIRY_RING_BLR(fairyRing(Location.ARDOUGNE_FARM, "BLR")),
	ARDOUGNE_TELEPORT(spell(Location.ARDOUGNE_FARM, Spell.ARDOUGNE_TELEPORT)
		.nexus(PortalNexus.Destination.ARDOUGNE)),

	// Hosidius (herb)
	XERICS_TALISMAN_GLADE(item(Location.HOSIDIUS, "Xeric's talisman (Xeric's Glade)",
		TravelKind.ITEM, TravelItem.XERICS_TALISMAN).primaryFor(HERB, ALLOTMENT, FLOWER)),
	HOUSE_PORTAL_HOSIDIUS(housePortal(Location.HOSIDIUS, HousePortal.HOSIDIUS).then(JourneyStep.LEAVE_HOUSE)),
	HOSIDIUS_TABLET(item(Location.HOSIDIUS, "Hosidius teleport tablet",
		TravelKind.TABLET, TravelItem.HOSIDIUS_TABLET)),
	CONSTRUCTION_CAPE_HOSIDIUS(item(Location.HOSIDIUS, "Construction cape or max cape (Hosidius)",
		TravelKind.CAPE, TravelItem.CONSTRUCTION_CAPE)),
	KHAREDSTS_MEMOIRS_LANCALLIUMS(item(Location.HOSIDIUS,
		"Book of the Dead / Kharedst's memoirs (Lunch by the Lancalliums)", TravelKind.ITEM, TravelItem.KHAREDSTS_MEMOIRS)
		.requires(Requirement.quest(Quest.THE_DEPTHS_OF_DESPAIR))),
	FAIRY_RING_AKR(fairyRing(Location.HOSIDIUS, "AKR")),
	SKILLS_NECKLACE_WOODCUTTING_GUILD(item(Location.HOSIDIUS, "Skills necklace (Woodcutting Guild)",
		TravelKind.JEWELLERY, TravelItem.SKILLS_NECKLACE).jewelleryBox(JewelleryBoxTier.FANCY)
		.requires(Requirement.skill(Skill.AGILITY, 45)).note("The stepping stone needs 45 Agility")
		.then(JourneyStep.way("Head east and cross the stepping stone just west of the farm (45 Agility)", "stepping stone"))),

	// Troll Stronghold (herb)
	STONY_BASALT_ROOF(item(Location.TROLL_STRONGHOLD, "Stony basalt (roof)",
		TravelKind.ITEM, TravelItem.STONY_BASALT).primaryFor(HERB)
		.requires(Requirement.diary(AchievementDiary.FREMENNIK, AchievementDiary.Tier.HARD),
			Requirement.skill(Skill.AGILITY, 73))),
	// The nexus Troll Stronghold portal lands at the entrance (2845, 3694), or on the roof with the hard Fremennik
	// diary (Shortest Path's data).
	STONY_BASALT_ENTRANCE(item(Location.TROLL_STRONGHOLD, "Stony basalt (entrance)",
		TravelKind.ITEM, TravelItem.STONY_BASALT).nexus(PortalNexus.Destination.TROLL_STRONGHOLD)
		.then(JourneyStep.STRONGHOLD_ROOF)),
	TROLLHEIM_TELEPORT(spell(Location.TROLL_STRONGHOLD, Spell.TROLLHEIM_TELEPORT)
		.then(JourneyStep.walk("Go down Trollheim to the Troll Stronghold entrance", "down to the stronghold",
			new WorldPoint(2845, 3694, 0)), JourneyStep.STRONGHOLD_ROOF)),

	// Harmony Island (herb)
	HARMONY_ISLAND_TELEPORT(spell(Location.HARMONY_ISLAND, Spell.HARMONY_ISLAND_TELEPORT)
		.nexus(PortalNexus.Destination.HARMONY_ISLAND).primaryFor(HERB, ALLOTMENT)),

	// Weiss (herb)
	ICY_BASALT(item(Location.WEISS, "Icy basalt", TravelKind.ITEM, TravelItem.ICY_BASALT)
		.nexus(PortalNexus.Destination.WEISS).primaryFor(HERB)),

	// Civitas illa Fortis / Ortus Farm (herb)
	QUETZAL_HUNTER_GUILD(quetzal(Location.CIVITAS_ILLA_FORTIS, "Quetzal whistle (Hunter Guild)")
		.primaryFor(HERB, ALLOTMENT, FLOWER)),
	HUNTER_CAPE(item(Location.CIVITAS_ILLA_FORTIS, "Hunter cape", TravelKind.CAPE, TravelItem.HUNTER_CAPE)
		.then(JourneyStep.way("Leave the Hunter Guild and head north-east to the farm", "out of the guild"))),
	MAX_CAPE_HUNTER_GUILD(item(Location.CIVITAS_ILLA_FORTIS, "Max cape (Hunter Guild)",
		TravelKind.CAPE, TravelItem.MAX_CAPE)
		.then(JourneyStep.way("Leave the Hunter Guild and head north-east to the farm", "out of the guild"))),
	CIVITAS_ILLA_FORTIS_TELEPORT(spell(Location.CIVITAS_ILLA_FORTIS, Spell.CIVITAS_ILLA_FORTIS_TELEPORT)
		.nexus(PortalNexus.Destination.CIVITAS_ILLA_FORTIS).note("Then the quetzal to the Hunter Guild")
		// The quetzal at the city's landing pad, Renu, is matched by name: its ID is one of the baby quetzal colours
		.then(JourneyStep.ride("Renu", "Take the quetzal to the Hunter Guild", "quetzal to the Hunter Guild",
			new WorldPoint(1696, 3141, 0)))),
	FAIRY_RING_AJP(fairyRing(Location.CIVITAS_ILLA_FORTIS, "AJP")),

	// Prifddinas (allotments)
	TELEPORT_CRYSTAL_PRIFDDINAS(item(Location.PRIFDDINAS, "Teleport crystal (Prifddinas)",
		TravelKind.ITEM, TravelItem.TELEPORT_CRYSTAL).requires(Requirement.quest(Quest.SONG_OF_THE_ELVES))
		.primaryFor(ALLOTMENT, FLOWER)),
	HOUSE_PORTAL_PRIFDDINAS(housePortal(Location.PRIFDDINAS, HousePortal.PRIFDDINAS).then(JourneyStep.LEAVE_HOUSE)),

	// Hops, north of Lumbridge
	LUMBRIDGE_TELEPORT_HOPS(spell(Location.LUMBRIDGE_HOPS, Spell.LUMBRIDGE_TELEPORT)),
	VARROCK_TELEPORT_HOPS(spell(Location.LUMBRIDGE_HOPS, Spell.VARROCK_TELEPORT)),
	COMBAT_BRACELET_CHAMPIONS_GUILD(item(Location.LUMBRIDGE_HOPS, "Combat bracelet (Champions' Guild)",
		TravelKind.JEWELLERY, TravelItem.COMBAT_BRACELET).jewelleryBox(JewelleryBoxTier.FANCY).primaryFor(HOPS)),

	// Hops, Seers' Village (north of McGrubor's Wood)
	CAMELOT_TELEPORT_SEERS_HOPS(spell(Location.SEERS_VILLAGE_HOPS, Spell.CAMELOT_TELEPORT).primaryFor(HOPS)),
	FAIRY_RING_ALS(fairyRing(Location.SEERS_VILLAGE_HOPS, "ALS")),
	COMBAT_BRACELET_RANGING_GUILD_HOPS(item(Location.SEERS_VILLAGE_HOPS, "Combat bracelet (Ranging Guild)",
		TravelKind.JEWELLERY, TravelItem.COMBAT_BRACELET).jewelleryBox(JewelleryBoxTier.FANCY)),

	// Hops, Yanille
	HOUSE_PORTAL_YANILLE(housePortal(Location.YANILLE_HOPS, HousePortal.YANILLE).primaryFor(HOPS)
		.then(JourneyStep.LEAVE_HOUSE)),
	FAIRY_RING_CIQ_HOPS(fairyRing(Location.YANILLE_HOPS, "CIQ")),

	// Hops, Aldarin
	FAIRY_RING_CKQ(fairyRing(Location.ALDARIN_HOPS, "CKQ").primaryFor(HOPS)),
	QUETZAL_ALDARIN(quetzal(Location.ALDARIN_HOPS, "Quetzal whistle (Aldarin)")),
	HOUSE_PORTAL_ALDARIN(housePortal(Location.ALDARIN_HOPS, HousePortal.ALDARIN).then(JourneyStep.LEAVE_HOUSE)),

	// Fossil Island (hardwoods): the pendant lands upstairs in the House on the Hill
	DIGSITE_PENDANT_FOSSIL_ISLAND(item(Location.FOSSIL_ISLAND, "Digsite pendant (Fossil Island)",
		TravelKind.JEWELLERY, TravelItem.DIGSITE_PENDANT).mountedDigsite().primaryFor(HARDWOOD)
		.then(JourneyStep.way("Leave the House on the Hill and head west to the hardwood trees, or take its magic mushtree to "
			+ "Mushroom Meadow", "down the hill"))),

	// Underwater seaweed: bank island north of Fossil Island, then Dive
	DIGSITE_PENDANT_UNDERWATER(item(Location.FOSSIL_ISLAND_UNDERWATER, "Digsite pendant (Fossil Island)",
		TravelKind.JEWELLERY, TravelItem.DIGSITE_PENDANT).mountedDigsite().primaryFor(SEAWEED)
		// Lands upstairs; the first ride's tile marks the teleport before the patches load
		.then(JourneyStep.exit("Leave the House on the Hill", "out of the House on the Hill",
				new WorldPoint(3763, 3869, 1)),
			JourneyStep.rideShortcut(74, "Rowboat",
				"Teeth-grip the zipline from the House on the Hill to the bank island",
				"Take the magic mushtree to the Museum Camp or walk north, then the rowboat out to sea to the bank island",
				"zipline or rowboat to the bank island", new WorldPoint(3724, 3807, 0)),
			JourneyStep.exit("Dive from the rowboat on the bank island, then swim south to the seaweed patches",
				"dive", new WorldPoint(3763, 3899, 0)))),

	// Locus Oasis (hardwood)
	QUETZAL_COLOSSAL_WYRM(quetzal(Location.LOCUS_OASIS, "Quetzal whistle (Colossal Wyrm Remains)")
		.requires(Requirement.unlock(Unlock.QUETZAL_COLOSSAL_WYRM)).primaryFor(HARDWOOD)),

	// Tai Bwo Wannai (calquat); it's also a walk from Brimhaven
	TAI_BWO_WANNAI_TELEPORT(item(Location.TAI_BWO_WANNAI, "Tai bwo wannai teleport scroll",
		TravelKind.TABLET, TravelItem.TAI_BWO_WANNAI_SCROLL).primaryFor(CALQUAT)),
	HOUSE_PORTAL_TAI_BWO(housePortal(Location.TAI_BWO_WANNAI, HousePortal.BRIMHAVEN).then(JourneyStep.LEAVE_HOUSE)),
	CONSTRUCTION_CAPE_TAI_BWO(item(Location.TAI_BWO_WANNAI, "Construction cape or max cape (Brimhaven)",
		TravelKind.CAPE, TravelItem.CONSTRUCTION_CAPE)),
	FAIRY_RING_CKR(fairyRing(Location.TAI_BWO_WANNAI, "CKR")),
	GLORY_TAI_BWO_WANNAI(item(Location.TAI_BWO_WANNAI, "Amulet of glory (Karamja)",
		TravelKind.JEWELLERY, TravelItem.AMULET_OF_GLORY).jewelleryBox(JewelleryBoxTier.ORNATE)),

	// Great Conch (calquat): house fairy ring via max/construction cape is the usual fast way
	FAIRY_RING_CJQ(fairyRing(Location.GREAT_CONCH, "CJQ").primaryFor(CALQUAT)
		.requires(Requirement.questStarted(Quest.TROUBLED_TORTUGANS))
		.then(JourneyStep.shortcut(50, "Climb the rocks south of the fairy ring, then run west to the calquat patch",
			"Run south around the cliff, then west to the calquat patch", "rocks south of the fairy ring"))),

	// Draynor Manor (belladonna). Existing manor/glory/explorer methods still go to the Falador farm.
	DRAYNOR_MANOR_TELEPORT_PATCH(spell(Location.DRAYNOR_MANOR, Spell.DRAYNOR_MANOR_TELEPORT)
		.nexus(PortalNexus.Destination.DRAYNOR_MANOR).primaryFor(BELLADONNA)),
	EXPLORERS_RING_DRAYNOR_MANOR(item(Location.DRAYNOR_MANOR, "Explorer's ring (cabbage patch)",
		TravelKind.DIARY_ITEM, TravelItem.EXPLORERS_RING).note("Ring 2: 3 uses per day")),
	GLORY_DRAYNOR_MANOR(item(Location.DRAYNOR_MANOR, "Amulet of glory (Draynor Village)",
		TravelKind.JEWELLERY, TravelItem.AMULET_OF_GLORY).jewelleryBox(JewelleryBoxTier.ORNATE)),
	FALADOR_TELEPORT_DRAYNOR_MANOR(spell(Location.DRAYNOR_MANOR, Spell.FALADOR_TELEPORT)),
	SPIRIT_TREE_PORT_SARIM_MANOR(spiritTree(Location.DRAYNOR_MANOR, "Spirit tree (Port Sarim)")
		.requires(Requirement.unlock(Unlock.SPIRIT_TREE_PORT_SARIM))),

	// Auburnvale (belladonna): AIS and the Auburnvale quetzal, not the Nemus Retreat camp walks
	FAIRY_RING_AIS_AUBURNVALE(fairyRing(Location.AUBURNVALE, "AIS").primaryFor(BELLADONNA)),
	QUETZAL_AUBURNVALE_BELLADONNA(quetzal(Location.AUBURNVALE, "Quetzal whistle (Auburnvale)")),
	PENDANT_OF_ATES_NEMUS_AUBURNVALE(item(Location.AUBURNVALE, "Pendant of Ates (Nemus Retreat)",
		TravelKind.ITEM, TravelItem.PENDANT_OF_ATES)
		.requires(Requirement.unlock(Unlock.ATES_STATUE_NEMUS_RETREAT))),

	// Canifis mushroom patch
	FAIRY_RING_CKS(fairyRing(Location.CANIFIS, "CKS").primaryFor(MUSHROOM)),
	DIARY_CAPE_CANIFIS(item(Location.CANIFIS, "Achievement diary cape (Le-sabrè)",
		TravelKind.CAPE, TravelItem.ACHIEVEMENT_DIARY_CAPE)),
	SALVE_GRAVEYARD_TELEPORT(spell(Location.CANIFIS, Spell.SALVE_GRAVEYARD_TELEPORT)
		.nexus(PortalNexus.Destination.SALVE_GRAVEYARD)),
	KHARYRLL_TELEPORT_CANIFIS(spell(Location.CANIFIS, Spell.KHARYRLL_TELEPORT)
		.nexus(PortalNexus.Destination.KHARYRLL)),
	FENKENSTRAINS_CASTLE_TELEPORT_CANIFIS(spell(Location.CANIFIS, Spell.FENKENSTRAINS_CASTLE_TELEPORT)
		.nexus(PortalNexus.Destination.FENKENSTRAINS_CASTLE)),
	SLAYER_RING_SLAYER_TOWER(item(Location.CANIFIS, "Slayer ring (Slayer Tower)",
		TravelKind.JEWELLERY, TravelItem.SLAYER_RING).requires(Requirement.quest(Quest.PRIEST_IN_PERIL))),

	// Al Kharid cactus. Gnome gliders are not planned (must be boarded at a specific stop).
	RING_OF_DUELING_EMIRS_ARENA(item(Location.AL_KHARID, "Ring of dueling (Emir's Arena)",
		TravelKind.JEWELLERY, TravelItem.RING_OF_DUELING).jewelleryBox(JewelleryBoxTier.BASIC).primaryFor(CACTUS)),
	GLORY_AL_KHARID(item(Location.AL_KHARID, "Amulet of glory (Al Kharid)",
		TravelKind.JEWELLERY, TravelItem.AMULET_OF_GLORY).jewelleryBox(JewelleryBoxTier.ORNATE));

	private final Location destination;
	private final String displayName;
	private final TravelKind kind;
	/** The spell to cast (or its tablet), or null. HOUSE_PORTAL methods use Teleport to House. */
	private final Spell spell;
	/** The teleport item, or null. */
	private final TravelItem item;
	private final int coins;
	/** Fairy ring code for FAIRY_RING methods, otherwise null. */
	private final String fairyRingCode;
	private final String note;
	/**
	 * Steps after landing and before the walk to the patch (a boat, a quetzal, an NPC who leads the way), in
	 * order; empty if it's just a walk. The guide shows them one at a time.
	 */
	private final List<JourneyStep> then;
	/** The rides in {@link #then} (boats, quetzals, Elkoy, a ladder out): each its own tick box on the Run tab. */
	private final List<JourneyStep> rides;
	/**
	 * The walking directions in {@link #then} (rocks, gates, stairs): part of the walk to the patch, not tick boxes of
	 * their own (elzerma, 2026-10-15: they ticked early at the Troll Stronghold and don't need boxes).
	 */
	private final List<JourneyStep> directions;
	/** Requirements beyond the spell's own and owning the item. */
	private final List<Requirement> requirements;
	private final Set<PatchType> primaryFor;
	/** The same teleport from a POH portal nexus, or null. */
	private final PortalNexus.Destination nexus;
	/** The same teleport from a POH jewellery box of at least this tier, or null. */
	private final JewelleryBoxTier jewelleryBox;
	/** The same teleport from a mounted digsite pendant in the portal nexus. */
	private final boolean mountedDigsite;

	TravelMethod(Def def)
	{
		this.destination = def.destination;
		this.displayName = def.displayName;
		this.kind = def.kind;
		this.spell = def.spell;
		this.item = def.item;
		this.coins = def.coins;
		this.fairyRingCode = def.fairyRingCode;
		this.note = def.note;
		this.then = Collections.unmodifiableList(def.then);
		final List<JourneyStep> rides = new ArrayList<>();
		final List<JourneyStep> directions = new ArrayList<>();
		for (JourneyStep step : def.then)
		{
			(step.getKind() == JourneyStep.Kind.RIDE ? rides : directions).add(step);
		}
		this.rides = Collections.unmodifiableList(rides);
		this.directions = Collections.unmodifiableList(directions);
		this.requirements = Collections.unmodifiableList(def.requirements);
		this.primaryFor = Collections.unmodifiableSet(def.primaryFor);
		this.nexus = def.nexus;
		this.jewelleryBox = def.jewelleryBox;
		this.mountedDigsite = def.mountedDigsite;
	}

	public boolean isPrimaryFor(PatchType type)
	{
		return primaryFor.contains(type);
	}

	private static Def spell(Location destination, Spell spell)
	{
		final Def def = new Def(destination, spell.getDisplayName(), TravelKind.SPELL);
		def.spell = spell;
		return def;
	}

	private static Def item(Location destination, String displayName, TravelKind kind, TravelItem item)
	{
		final Def def = new Def(destination, displayName, kind);
		def.item = item;
		return def;
	}

	private static Def fairyRing(Location destination, String code)
	{
		final Def def = new Def(destination, "Fairy ring " + code, TravelKind.FAIRY_RING);
		def.fairyRingCode = code;
		def.requirements.add(Requirement.unlock(Unlock.FAIRY_RINGS));
		return def;
	}

	private static Def spiritTree(Location destination, String displayName)
	{
		final Def def = new Def(destination, displayName, TravelKind.SPIRIT_TREE);
		def.requirements.add(Requirement.unlock(Unlock.SPIRIT_TREES));
		return def;
	}

	/** A balloon flight: Enlightened Journey, and the route from the basket it leaves from unlocked. */
	private static Def balloon(Location destination, String displayName)
	{
		final Def def = new Def(destination, displayName, TravelKind.BALLOON);
		def.requirements.add(Requirement.quest(Quest.ENLIGHTENED_JOURNEY));
		def.requirements.add(Requirement.unlock(Unlock.BALLOON_GRAND_TREE));
		return def;
	}

	private static Def housePortal(Location destination, HousePortal portal)
	{
		final Def def = new Def(destination, "Teleport to House (" + portal.getDisplayName() + " portal)",
			TravelKind.HOUSE_PORTAL);
		def.spell = Spell.TELEPORT_TO_HOUSE;
		def.requirements.add(Requirement.housePortal(portal));
		def.note = "Lands inside the house unless it is set to teleport outside";
		return def;
	}

	private static Def quetzal(Location destination, String displayName)
	{
		final Def def = new Def(destination, displayName, TravelKind.QUETZAL);
		def.item = TravelItem.QUETZAL_WHISTLE;
		return def;
	}

	private static final class Def
	{
		private final Location destination;
		private final String displayName;
		private final TravelKind kind;
		private Spell spell;
		private TravelItem item;
		private int coins;
		private String fairyRingCode;
		private String note;
		private final List<JourneyStep> then = new ArrayList<>();
		private final List<Requirement> requirements = new ArrayList<>();
		private final Set<PatchType> primaryFor = EnumSet.noneOf(PatchType.class);
		private PortalNexus.Destination nexus;
		private JewelleryBoxTier jewelleryBox;
		private boolean mountedDigsite;

		private Def(Location destination, String displayName, TravelKind kind)
		{
			this.destination = destination;
			this.displayName = displayName;
			this.kind = kind;
		}

		Def primaryFor(PatchType... types)
		{
			primaryFor.addAll(Arrays.asList(types));
			return this;
		}

		Def requires(Requirement... more)
		{
			requirements.addAll(Arrays.asList(more));
			return this;
		}

		Def coins(int amount)
		{
			coins = amount;
			return this;
		}

		Def note(String text)
		{
			note = text;
			return this;
		}

		Def then(JourneyStep... steps)
		{
			then.addAll(Arrays.asList(steps));
			return this;
		}

		Def nexus(PortalNexus.Destination destination)
		{
			nexus = destination;
			return this;
		}

		Def jewelleryBox(JewelleryBoxTier tier)
		{
			jewelleryBox = tier;
			return this;
		}

		Def mountedDigsite()
		{
			mountedDigsite = true;
			return this;
		}
	}
}
