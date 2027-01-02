package com.grim3212.assorted.wands.gametest;

import com.grim3212.assorted.lib.core.network.CycleModePacket;
import com.grim3212.assorted.lib.util.NBTHelper;
import com.grim3212.assorted.wands.common.item.WandBreakingItem;
import com.grim3212.assorted.wands.common.item.WandBuildingItem;
import com.grim3212.assorted.wands.common.item.WandMiningItem;
import com.grim3212.assorted.wands.common.item.WandsItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static com.grim3212.assorted.lib.test.TestSupport.*;
import static com.grim3212.assorted.wands.gametest.WandsTestSupport.*;

/**
 * Wands: mining, building and breaking, and their modes.
 */
final class WandTests {

    private WandTests() {
    }

    static void register(BiConsumer<String, Consumer<GameTestHelper>> out) {
        out.accept("mining_wand_cycles_and_mines", WandTests::miningWandCyclesAndMines);
        out.accept("building_wand_builds_and_consumes_blocks", WandTests::buildingWandBuildsAndConsumesBlocks);
        out.accept("building_wand_charges_for_every_part_of_a_block", WandTests::buildingWandChargesForEveryPartOfABlock);
        out.accept("building_wand_keeps_each_players_first_corner", WandTests::buildingWandKeepsEachPlayersFirstCorner);
        out.accept("mining_wand_dirt_mode_clears_grass_plants", WandTests::miningWandDirtModeClearsGrassPlants);
        out.accept("mining_wand_dirt_mode_takes_every_soil", WandTests::miningWandDirtModeTakesEverySoil);
        out.accept("breaking_wands_clear_their_modes", WandTests::breakingWandsClearTheirModes);
    }

    /**
     * Cycles the mining wand's mode through the packet handler, then the two-click selection that
     * mines everything between corners; the {@code Start} assertions watch the anchor in {@code custom_data}.
     */
    private static void miningWandCyclesAndMines(GameTestHelper helper) {
        WandMiningItem wand = WandsItems.MINING_WAND.get();
        ItemStack stack = new ItemStack(wand);

        ServerPlayer player = survivalPlayer(helper, stack);
        stand(helper, player, new BlockPos(3, 1, 2));
        wand.onCraftedBy(stack, player);
        helper.assertValueEqual(NBTHelper.getString(stack, "Mode"), "mineall", "the mode a freshly crafted mining wand starts in");

        CycleModePacket.handle(new CycleModePacket(InteractionHand.MAIN_HAND), player);
        helper.assertValueEqual(NBTHelper.getString(player.getItemInHand(InteractionHand.MAIN_HAND), "Mode"), "minedirt", "the mode after one cycle");

        // Back round to mineall: a plain mining wand only has the three non reinforced modes.
        CycleModePacket.handle(new CycleModePacket(InteractionHand.MAIN_HAND), player);
        CycleModePacket.handle(new CycleModePacket(InteractionHand.MAIN_HAND), player);
        helper.assertValueEqual(NBTHelper.getString(player.getItemInHand(InteractionHand.MAIN_HAND), "Mode"), "mineall", "the mode after cycling all the way round");

        final BlockPos start = new BlockPos(2, 1, 4);
        final BlockPos middle = new BlockPos(3, 1, 4);
        final BlockPos end = new BlockPos(4, 1, 4);
        helper.setBlock(start, Blocks.STONE);
        helper.setBlock(middle, Blocks.STONE);
        helper.setBlock(end, Blocks.STONE);

        useOnTopOf(helper, player, start);
        helper.assertTrue(NBTHelper.hasTag(player.getItemInHand(InteractionHand.MAIN_HAND), "Start"), "the first click did not record a selection start");

        useOnTopOf(helper, player, end);

        helper.assertBlockPresent(Blocks.AIR, start);
        helper.assertBlockPresent(Blocks.AIR, middle);
        helper.assertBlockPresent(Blocks.AIR, end);
        helper.assertItemEntityPresent(Items.COBBLESTONE, middle, 3.0D);
        helper.assertFalse(NBTHelper.hasTag(player.getItemInHand(InteractionHand.MAIN_HAND), "Start"), "the selection was not cleared after mining");
        helper.assertValueEqual(player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue(), 1, "wand durability spent");

        helper.succeed();
    }

    /**
     * The building wand fills the gap between two corners, pays for it out of the inventory, and
     * refuses when the inventory cannot cover it.
     */
    private static void buildingWandBuildsAndConsumesBlocks(GameTestHelper helper) {
        final BlockPos start = new BlockPos(2, 1, 2);
        final BlockPos gap = new BlockPos(2, 1, 3);
        final BlockPos end = new BlockPos(2, 1, 4);
        final BlockPos poorStart = new BlockPos(6, 1, 2);
        final BlockPos poorGap = new BlockPos(6, 1, 3);
        final BlockPos poorEnd = new BlockPos(6, 1, 4);

        for (BlockPos corner : List.of(start, end, poorStart, poorEnd)) {
            helper.setBlock(corner, Blocks.STONE);
        }

        WandBuildingItem wand = WandsItems.BUILDING_WAND.get();
        ItemStack stack = new ItemStack(wand);
        ServerPlayer player = survivalPlayer(helper, stack);
        stand(helper, player, new BlockPos(4, 1, 3));
        wand.onCraftedBy(stack, player);
        helper.assertValueEqual(NBTHelper.getString(stack, "Mode"), "buildbox", "the mode a freshly crafted building wand starts in");

        player.getInventory().add(new ItemStack(Blocks.STONE, 8));

        useOnTopOf(helper, player, start);
        helper.assertTrue(NBTHelper.hasTag(player.getItemInHand(InteractionHand.MAIN_HAND), "Start"), "the first click did not record a selection start");
        useOnTopOf(helper, player, end);

        helper.assertBlockPresent(Blocks.STONE, gap);
        helper.assertValueEqual(countInInventory(player, Blocks.STONE.asItem()), 7, "stone left after the wand filled one gap");
        helper.assertValueEqual(player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue(), 1, "building wand durability spent");

        // The same two clicks again with nothing to build from.
        removeFromInventory(player, Blocks.STONE.asItem());
        useOnTopOf(helper, player, poorStart);
        useOnTopOf(helper, player, poorEnd);

        helper.assertBlockPresent(Blocks.AIR, poorGap);
        helper.assertValueEqual(player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue(), 1, "the wand should not wear when it refuses to build");

        helper.succeed();
    }

    /**
     * A block holding several of its item, like four candles, is copied whole, so each copy costs that many;
     * at one item a copy the wand turned one candle into four. A bottom slab is one slab, not the two of a double.
     */
    private static void buildingWandChargesForEveryPartOfABlock(GameTestHelper helper) {
        final BlockPos start = new BlockPos(2, 1, 2);
        final BlockPos gap = new BlockPos(2, 1, 3);
        final BlockPos end = new BlockPos(2, 1, 4);
        final BlockPos slabStart = new BlockPos(6, 1, 2);
        final BlockPos slabGap = new BlockPos(6, 1, 3);
        final BlockPos slabEnd = new BlockPos(6, 1, 4);

        final BlockState fourCandles = Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 4);
        helper.setBlock(start, fourCandles);
        helper.setBlock(end, fourCandles);
        helper.setBlock(slabStart, Blocks.STONE_SLAB);
        helper.setBlock(slabEnd, Blocks.STONE_SLAB);

        WandBuildingItem wand = WandsItems.BUILDING_WAND.get();
        ItemStack stack = new ItemStack(wand);
        ServerPlayer player = survivalPlayer(helper, stack);
        stand(helper, player, new BlockPos(4, 1, 3));
        wand.onCraftedBy(stack, player);

        // One short of the four the gap takes.
        player.getInventory().add(new ItemStack(Items.CANDLE, 3));
        useOnTopOf(helper, player, start);
        useOnTopOf(helper, player, end);

        helper.assertBlockPresent(Blocks.AIR, gap);
        helper.assertValueEqual(countInInventory(player, Items.CANDLE), 3, "candles left after the wand refused to build four from three");

        player.getInventory().add(new ItemStack(Items.CANDLE, 3));
        useOnTopOf(helper, player, start);
        useOnTopOf(helper, player, end);

        helper.assertBlockState(gap, state -> state == fourCandles, state -> Component.literal("four candles in the gap, not " + state));
        helper.assertValueEqual(countInInventory(player, Items.CANDLE), 2, "candles left after the wand built a block of four");

        player.getInventory().add(new ItemStack(Blocks.STONE_SLAB, 2));
        useOnTopOf(helper, player, slabStart);
        useOnTopOf(helper, player, slabEnd);

        helper.assertBlockPresent(Blocks.STONE_SLAB, slabGap);
        helper.assertValueEqual(countInInventory(player, Blocks.STONE_SLAB.asItem()), 1, "slabs left after the wand built one bottom slab");

        helper.succeed();
    }

    /**
     * Two players' selections overlap: each wand checks the second corner against the first corner saved on its own
     * stack. The first corner's block was once kept on the item, which every wand shares, so whoever clicked last
     * decided it and the other player was told the corners did not match.
     */
    private static void buildingWandKeepsEachPlayersFirstCorner(GameTestHelper helper) {
        final BlockPos stoneStart = new BlockPos(2, 1, 2);
        final BlockPos stoneGap = new BlockPos(2, 1, 3);
        final BlockPos stoneEnd = new BlockPos(2, 1, 4);
        final BlockPos planksStart = new BlockPos(6, 1, 2);
        final BlockPos planksGap = new BlockPos(6, 1, 3);
        final BlockPos planksEnd = new BlockPos(6, 1, 4);
        helper.setBlock(stoneStart, Blocks.STONE);
        helper.setBlock(stoneEnd, Blocks.STONE);
        helper.setBlock(planksStart, Blocks.OAK_PLANKS);
        helper.setBlock(planksEnd, Blocks.OAK_PLANKS);

        WandBuildingItem wand = WandsItems.BUILDING_WAND.get();
        ItemStack stoneStack = new ItemStack(wand);
        ServerPlayer stoneBuilder = survivalPlayer(helper, stoneStack);
        stand(helper, stoneBuilder, new BlockPos(3, 1, 3));
        wand.onCraftedBy(stoneStack, stoneBuilder);
        stoneBuilder.getInventory().add(new ItemStack(Blocks.STONE, 4));

        ItemStack planksStack = new ItemStack(wand);
        ServerPlayer planksBuilder = survivalPlayer(helper, planksStack);
        stand(helper, planksBuilder, new BlockPos(5, 1, 3));
        wand.onCraftedBy(planksStack, planksBuilder);
        planksBuilder.getInventory().add(new ItemStack(Blocks.OAK_PLANKS, 4));

        useOnTopOf(helper, stoneBuilder, stoneStart);
        useOnTopOf(helper, planksBuilder, planksStart);
        useOnTopOf(helper, stoneBuilder, stoneEnd);
        useOnTopOf(helper, planksBuilder, planksEnd);

        helper.assertBlockPresent(Blocks.STONE, stoneGap);
        helper.assertBlockPresent(Blocks.OAK_PLANKS, planksGap);
        helper.assertValueEqual(countInInventory(stoneBuilder, Blocks.STONE.asItem()), 3, "stone left after the first player's wand filled its gap");
        helper.assertValueEqual(countInInventory(planksBuilder, Blocks.OAK_PLANKS.asItem()), 3, "planks left after the second player's wand filled its gap");
        helper.succeed();
    }

    /**
     * The mining wand's dirt mode takes ground plants along with the soil but leaves underwater ones
     * alone. Grass and ferns only fall under {@code #minecraft:replaceable_by_trees}, which also holds water plants, so a fluid guard keeps those out.
     */
    private static void miningWandDirtModeClearsGrassPlants(GameTestHelper helper) {
        final BlockPos start = new BlockPos(6, 2, 2);
        final BlockPos middle = new BlockPos(6, 2, 3);
        final BlockPos end = new BlockPos(6, 2, 4);

        for (BlockPos plant : List.of(start, middle, end)) {
            helper.setBlock(plant.below(), Blocks.GRASS_BLOCK);
        }
        helper.setBlock(start, Blocks.SHORT_GRASS);
        helper.setBlock(middle, Blocks.SEAGRASS);
        helper.setBlock(end, Blocks.FERN);

        WandMiningItem wand = WandsItems.MINING_WAND.get();
        ItemStack stack = new ItemStack(wand);
        ServerPlayer player = survivalPlayer(helper, stack);
        stand(helper, player, new BlockPos(4, 1, 3));
        wand.onCraftedBy(stack, player);

        CycleModePacket.handle(new CycleModePacket(InteractionHand.MAIN_HAND), player);
        helper.assertValueEqual(NBTHelper.getString(player.getItemInHand(InteractionHand.MAIN_HAND), "Mode"), "minedirt", "the mode the plants are cleared in");

        useOnTopOf(helper, player, start);
        useOnTopOf(helper, player, end);

        for (BlockPos cleared : List.of(start, end)) {
            helper.assertBlockPresent(Blocks.AIR, cleared);
        }
        // Seagrass shares the plants' tag but carries water as its fluid state, so only the fluid guard keeps the sweep off it.
        helper.assertBlockPresent(Blocks.SEAGRASS, middle);
        // The ground is a layer below the selection, so the sweep must not have taken it either.
        helper.assertBlockPresent(Blocks.GRASS_BLOCK, middle.below());

        helper.succeed();
    }

    /**
     * The mining wand's dirt mode takes every kind of soil, not just what 26.2's narrowed
     * {@code #minecraft:dirt} still holds, and leaves stone in the same sweep alone.
     */
    private static void miningWandDirtModeTakesEverySoil(GameTestHelper helper) {
        final List<BlockPos> soil = List.of(new BlockPos(1, 1, 5), new BlockPos(2, 1, 5), new BlockPos(4, 1, 5), new BlockPos(5, 1, 5));
        final BlockPos stone = new BlockPos(3, 1, 5);
        helper.setBlock(soil.get(0), Blocks.PODZOL);
        helper.setBlock(soil.get(1), Blocks.MYCELIUM);
        helper.setBlock(stone, Blocks.STONE);
        helper.setBlock(soil.get(2), Blocks.MUD);
        helper.setBlock(soil.get(3), Blocks.MOSS_BLOCK);

        WandMiningItem wand = WandsItems.MINING_WAND.get();
        ItemStack stack = new ItemStack(wand);
        ServerPlayer player = survivalPlayer(helper, stack);
        stand(helper, player, new BlockPos(3, 1, 3));
        wand.onCraftedBy(stack, player);

        CycleModePacket.handle(new CycleModePacket(InteractionHand.MAIN_HAND), player);
        helper.assertValueEqual(NBTHelper.getString(player.getItemInHand(InteractionHand.MAIN_HAND), "Mode"), "minedirt", "the mode the soil is dug in");

        useOnTopOf(helper, player, soil.get(0));
        useOnTopOf(helper, player, soil.get(3));

        for (BlockPos dug : soil) {
            helper.assertBlockPresent(Blocks.AIR, dug);
        }
        helper.assertBlockPresent(Blocks.STONE, stone);

        helper.succeed();
    }

    /**
     * The breaking wand in its default weak mode clears what a piston would break and nothing else,
     * and the reinforced one cycled to break-all clears stone as well.
     */
    private static void breakingWandsClearTheirModes(GameTestHelper helper) {
        final BlockPos torchStart = new BlockPos(1, 1, 1);
        final BlockPos torchMiddle = new BlockPos(2, 1, 1);
        final BlockPos torchEnd = new BlockPos(3, 1, 1);
        final BlockPos stoneStart = new BlockPos(5, 1, 1);
        final BlockPos stoneMiddle = new BlockPos(6, 1, 1);
        final BlockPos stoneEnd = new BlockPos(7, 1, 1);

        for (BlockPos torch : List.of(torchStart, torchMiddle, torchEnd)) {
            helper.setBlock(torch, Blocks.TORCH);
        }
        for (BlockPos stone : List.of(stoneStart, stoneMiddle, stoneEnd)) {
            helper.setBlock(stone, Blocks.STONE);
        }

        WandBreakingItem wand = WandsItems.BREAKING_WAND.get();
        ItemStack stack = new ItemStack(wand);
        ServerPlayer player = survivalPlayer(helper, stack);
        stand(helper, player, new BlockPos(4, 1, 3));
        wand.onCraftedBy(stack, player);
        helper.assertValueEqual(NBTHelper.getString(stack, "Mode"), "breakweak", "the mode a freshly crafted breaking wand starts in");

        useOnTopOf(helper, player, torchStart);
        useOnTopOf(helper, player, torchEnd);

        helper.assertBlockPresent(Blocks.AIR, torchStart);
        helper.assertBlockPresent(Blocks.AIR, torchMiddle);
        helper.assertBlockPresent(Blocks.AIR, torchEnd);
        // Weak mode leaves stone alone: the wand decides per block, not per selection.
        helper.assertBlockPresent(Blocks.STONE, stoneMiddle);
        helper.assertValueEqual(player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue(), 1, "breaking wand durability spent");

        WandBreakingItem reinforced = WandsItems.REINFORCED_BREAKING_WAND.get();
        ItemStack reinforcedStack = new ItemStack(reinforced);
        reinforced.onCraftedBy(reinforcedStack, player);
        player.setItemInHand(InteractionHand.MAIN_HAND, reinforcedStack);

        CycleModePacket.handle(new CycleModePacket(InteractionHand.MAIN_HAND), player);
        helper.assertValueEqual(NBTHelper.getString(player.getItemInHand(InteractionHand.MAIN_HAND), "Mode"), "breakall", "the mode after one cycle on a reinforced breaking wand");

        useOnTopOf(helper, player, stoneStart);
        useOnTopOf(helper, player, stoneEnd);

        helper.assertBlockPresent(Blocks.AIR, stoneStart);
        helper.assertBlockPresent(Blocks.AIR, stoneMiddle);
        helper.assertBlockPresent(Blocks.AIR, stoneEnd);
        helper.assertValueEqual(player.getItemInHand(InteractionHand.MAIN_HAND).getDamageValue(), 1, "reinforced breaking wand durability spent");

        helper.succeed();
    }
}
