package com.grim3212.assorted.multitools.data;

import com.grim3212.assorted.lib.core.conditions.ConditionalRecipeProvider;
import com.grim3212.assorted.lib.core.conditions.LibConditionProvider;
import com.grim3212.assorted.lib.core.tool.ToolTiers;
import com.grim3212.assorted.lib.util.LibCommonTags;
import com.grim3212.assorted.multitools.Constants;
import com.grim3212.assorted.multitools.api.MultitoolsTags;
import com.grim3212.assorted.multitools.common.item.MultiToolItem;
import com.grim3212.assorted.multitools.common.item.MultitoolsItems;
import com.grim3212.assorted.multitools.config.MaterialSwitches;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MultitoolsRecipes extends ConditionalRecipeProvider {

    public MultitoolsRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Constants.MOD_ID);
    }

    @Override
    public void registerConditions() {
        // Each pattern adds its own material condition as it builds.
    }

    @Override
    public void buildRecipes() {
        super.buildRecipes();

        multiTool(MultitoolsItems.WOODEN_MULTITOOL.get(), ItemTags.PLANKS, Items.WOODEN_PICKAXE, Items.WOODEN_SHOVEL, Items.WOODEN_AXE, Items.WOODEN_HOE, Items.WOODEN_SWORD);
        multiTool(MultitoolsItems.STONE_MULTITOOL.get(), ItemTags.STONE_TOOL_MATERIALS, Items.STONE_PICKAXE, Items.STONE_SHOVEL, Items.STONE_AXE, Items.STONE_HOE, Items.STONE_SWORD);
        multiTool(MultitoolsItems.GOLDEN_MULTITOOL.get(), LibCommonTags.Items.INGOTS_GOLD, Items.GOLDEN_PICKAXE, Items.GOLDEN_SHOVEL, Items.GOLDEN_AXE, Items.GOLDEN_HOE, Items.GOLDEN_SWORD);
        multiTool(MultitoolsItems.IRON_MULTITOOL.get(), LibCommonTags.Items.INGOTS_IRON, Items.IRON_PICKAXE, Items.IRON_SHOVEL, Items.IRON_AXE, Items.IRON_HOE, Items.IRON_SWORD);
        multiTool(MultitoolsItems.DIAMOND_MULTITOOL.get(), LibCommonTags.Items.GEMS_DIAMOND, Items.DIAMOND_PICKAXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_AXE, Items.DIAMOND_HOE, Items.DIAMOND_SWORD);
        multiTool(MultitoolsItems.NETHERITE_MULTITOOL.get(), LibCommonTags.Items.INGOTS_NETHERITE, Items.NETHERITE_PICKAXE, Items.NETHERITE_SHOVEL, Items.NETHERITE_AXE, Items.NETHERITE_HOE, Items.NETHERITE_SWORD);

        ToolTiers.get().extras().forEach((name, tier) -> extraMultiTool(MultitoolsItems.EXTRA_MULTITOOLS.get(name).get(), name, tier.getRepairItems()));

        this.addConditions(switchedOn(MultitoolsItems.NETHERITE_MULTITOOL.get()), ResourceLocation.parse(id(MultitoolsItems.NETHERITE_MULTITOOL.get()) + "_smithing"));
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(MultitoolsItems.DIAMOND_MULTITOOL.get()), Ingredient.of(Blocks.NETHERITE_BLOCK), RecipeCategory.TOOLS, MultitoolsItems.NETHERITE_MULTITOOL.get())
                .unlocks("has_netherite_block", has(Blocks.NETHERITE_BLOCK)).save(this.output, ResourceLocation.parse(id(MultitoolsItems.NETHERITE_MULTITOOL.get()) + "_smithing"));
    }

    private void multiTool(MultiToolItem output, TagKey<Item> input, ItemLike pickaxe, ItemLike shovel, ItemLike axe, ItemLike hoe, ItemLike sword) {
        ResourceLocation id = id(output.asItem());
        this.addConditions(itemTagExists(input), id);
        this.addConditions(switchedOn(output), id);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, output).requires(pickaxe).requires(shovel).requires(axe).requires(hoe).requires(sword)
                .requires(Ingredient.of(input)).requires(Ingredient.of(input)).requires(Ingredient.of(input)).requires(Ingredient.of(input))
                .unlockedBy("has_item", has(input)).save(this.output, id);
    }

    /**
     * The five tools come from their {@code c:<kind>/<material>} tags rather than items, so this mod does not need
     * Assorted Gear Sets; the recipe only loads once some mod fills all five and the material itself.
     */
    private void extraMultiTool(MultiToolItem output, String material, TagKey<Item> input) {
        ResourceLocation id = id(output.asItem());
        List<LibConditionProvider> conditions = new ArrayList<>(List.of(itemTagExists(input)));
        ShapelessRecipeBuilder builder = ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, output);
        for (String kind : MultitoolsTags.RECIPE_TOOL_KINDS) {
            TagKey<Item> tools = MultitoolsTags.materialTools(kind, material);
            conditions.add(itemTagExists(tools));
            builder.requires(Ingredient.of(tools));
        }
        this.addConditions(and(conditions.toArray(LibConditionProvider[]::new)), id);
        this.addConditions(switchedOn(output), id);

        builder.requires(Ingredient.of(input)).requires(Ingredient.of(input)).requires(Ingredient.of(input)).requires(Ingredient.of(input))
                .unlockedBy("has_item", has(input)).save(this.output, id);
    }

    /** The condition that a multitool's material is switched on in the config. */
    private LibConditionProvider switchedOn(MultiToolItem output) {
        return partEnabled(MaterialSwitches.part(output.getToolTier().getName()));
    }
}
