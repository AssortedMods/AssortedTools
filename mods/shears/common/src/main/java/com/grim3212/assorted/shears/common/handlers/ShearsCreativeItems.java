package com.grim3212.assorted.shears.common.handlers;

import com.grim3212.assorted.lib.core.creative.CreativeTabItems;
import com.grim3212.assorted.lib.core.creative.SharedCreativeTabs;
import com.grim3212.assorted.lib.family.Families;
import com.grim3212.assorted.shears.Constants;
import com.grim3212.assorted.shears.ShearsCommonMod;
import com.grim3212.assorted.shears.common.item.ShearsItems;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** This part's share of the Assorted Tools tab, which every part asks for and the first to load registers. */
public class ShearsCreativeItems {

    public static final ResourceKey<CreativeModeTab> TAB = Families.tab(Constants.FAMILY_ID);

    public static void init() {
        SharedCreativeTabs.add(TAB, 130, ShearsCreativeItems::items);
    }

    private static List<ItemStack> items() {
        CreativeTabItems items = new CreativeTabItems();
        ShearsItems.shears().stream().filter(shears -> ShearsCommonMod.COMMON_CONFIG.materials.isEnabled(shears.getToolTier().getName())).forEach(shears -> items.addIfObtainable(shears, shears.getToolTier().getRepairItems()));
        return items.getItems();
    }
}
