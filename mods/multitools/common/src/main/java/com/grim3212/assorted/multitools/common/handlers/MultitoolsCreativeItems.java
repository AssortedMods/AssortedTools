package com.grim3212.assorted.multitools.common.handlers;

import com.grim3212.assorted.lib.core.creative.CreativeTabItems;
import com.grim3212.assorted.lib.core.creative.SharedCreativeTabs;
import com.grim3212.assorted.lib.family.Families;
import com.grim3212.assorted.multitools.Constants;
import com.grim3212.assorted.multitools.MultitoolsCommonMod;
import com.grim3212.assorted.multitools.common.item.MultitoolsItems;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** This part's share of the Assorted Tools tab, which every part asks for and the first to load registers. */
public class MultitoolsCreativeItems {

    public static final ResourceKey<CreativeModeTab> TAB = Families.tab(Constants.FAMILY_ID);

    public static void init() {
        SharedCreativeTabs.add(TAB, 110, MultitoolsCreativeItems::items);
    }

    private static List<ItemStack> items() {
        CreativeTabItems items = new CreativeTabItems();
        MultitoolsItems.multitools().stream().filter(multitool -> MultitoolsCommonMod.COMMON_CONFIG.materials.isEnabled(multitool.getToolTier().getName())).forEach(multitool -> items.addIfObtainable(multitool, multitool.getToolTier().getRepairItems()));
        return items.getItems();
    }
}
