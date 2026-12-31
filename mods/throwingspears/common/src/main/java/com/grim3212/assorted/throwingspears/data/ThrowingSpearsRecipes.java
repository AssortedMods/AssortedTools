package com.grim3212.assorted.throwingspears.data;

import com.grim3212.assorted.lib.core.conditions.ConditionalRecipeProvider;
import com.grim3212.assorted.lib.core.conditions.LibConditionProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import com.grim3212.assorted.lib.core.tool.ToolTiers;
import com.grim3212.assorted.lib.util.LibCommonTags;
import com.grim3212.assorted.throwingspears.Constants;
import com.grim3212.assorted.throwingspears.common.item.BetterSpearItem;
import com.grim3212.assorted.throwingspears.common.item.ThrowingSpearsItems;
import com.grim3212.assorted.throwingspears.config.MaterialSwitches;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.concurrent.CompletableFuture;

public class ThrowingSpearsRecipes extends ConditionalRecipeProvider {

    public ThrowingSpearsRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Constants.MOD_ID);
    }

    @Override
    public void registerConditions() {
        // Each pattern adds its own material condition as it builds.
    }

    @Override
    public void buildRecipes() {
        super.buildRecipes();

        spearPattern(ThrowingSpearsItems.WOOD_THROWING_SPEAR.get(), ItemTags.PLANKS);
        spearPattern(ThrowingSpearsItems.STONE_THROWING_SPEAR.get(), ItemTags.STONE_TOOL_MATERIALS);
        spearPattern(ThrowingSpearsItems.GOLD_THROWING_SPEAR.get(), LibCommonTags.Items.INGOTS_GOLD);
        spearPattern(ThrowingSpearsItems.IRON_THROWING_SPEAR.get(), LibCommonTags.Items.INGOTS_IRON);
        spearPattern(ThrowingSpearsItems.DIAMOND_THROWING_SPEAR.get(), LibCommonTags.Items.GEMS_DIAMOND);
        spearPattern(ThrowingSpearsItems.NETHERITE_THROWING_SPEAR.get(), LibCommonTags.Items.INGOTS_NETHERITE);

        ToolTiers.get().extras().forEach((name, tier) -> spearPattern(ThrowingSpearsItems.EXTRA_SPEARS.get(name).get(), tier.getRepairItems()));

        this.addConditions(switchedOn(ThrowingSpearsItems.NETHERITE_THROWING_SPEAR.get()), ResourceLocation.parse(id(ThrowingSpearsItems.NETHERITE_THROWING_SPEAR.get()) + "_smithing"));
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(ThrowingSpearsItems.DIAMOND_THROWING_SPEAR.get()), Ingredient.of(LibCommonTags.Items.INGOTS_NETHERITE), RecipeCategory.COMBAT, ThrowingSpearsItems.NETHERITE_THROWING_SPEAR.get())
                .unlocks("has_netherite_ingot", has(LibCommonTags.Items.INGOTS_NETHERITE)).save(this.output, ResourceLocation.parse(id(ThrowingSpearsItems.NETHERITE_THROWING_SPEAR.get()) + "_smithing"));
    }

    /**
     * The shaft laid flat with the head at its end. The old diagonal mirrored vanilla's spear, and the head above two
     * sticks is vanilla's shovel, and shaped recipes match mirrored patterns too.
     */
    private void spearPattern(BetterSpearItem output, TagKey<Item> input) {
        ResourceLocation id = id(output.asItem());
        this.addConditions(itemTagExists(input), id);
        this.addConditions(switchedOn(output), id);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, output).define('S', LibCommonTags.Items.RODS_WOODEN).define('I', input).pattern("SSI").unlockedBy("has_item", has(input)).save(this.output, id);
    }

    /** The condition that a spear's material is switched on in the config. */
    private LibConditionProvider switchedOn(BetterSpearItem output) {
        return partEnabled(MaterialSwitches.part(output.getToolTier().getName()));
    }
}
