package com.grim3212.assorted.hammers;

import com.grim3212.assorted.hammers.common.handlers.HammersCreativeItems;
import com.grim3212.assorted.hammers.common.item.HammersItems;
import com.grim3212.assorted.hammers.config.HammersCommonConfig;
import com.grim3212.assorted.lib.family.Families;
import com.grim3212.assorted.lib.migration.MovedIds;
import net.minecraft.resources.ResourceLocation;

/**
 * Loader-agnostic startup. Both loader entry points call {@link #init()} and nothing else; anything
 * a loader needs beyond it goes through AssortedLib's {@code Services}.
 */
public class HammersCommonMod {

    public static final HammersCommonConfig COMMON_CONFIG = new HammersCommonConfig();

    public static void init() {
        Constants.LOG.info(Constants.MOD_NAME + " starting up...");
        Families.join(Constants.MOD_ID, Constants.FAMILY_ID)
                .icon(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "iron_hammer"), 140)
                .manualOrder(120);

        HammersItems.init();
        HammersCreativeItems.init();

        // Recipes unlocked when this was all one mod carry over to their new ids.
        MovedIds.inherit(Constants.FAMILY_ID, Constants.MOD_ID);
    }
}
