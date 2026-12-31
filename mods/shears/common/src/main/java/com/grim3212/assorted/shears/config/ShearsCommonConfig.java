package com.grim3212.assorted.shears.config;

import com.grim3212.assorted.shears.Constants;
import com.grim3212.assorted.lib.config.ConfigurationType;
import com.grim3212.assorted.lib.config.IConfigurationBuilder;
import com.grim3212.assorted.lib.core.tool.ToolTier;
import com.grim3212.assorted.lib.core.tool.ToolTiers;
import com.grim3212.assorted.lib.platform.Services;

import java.util.ArrayList;
import java.util.List;

public class ShearsCommonConfig {

    public final MaterialSwitches materials;

    public ShearsCommonConfig() {
        // Needed at registration, which is not reloadable: a switch is read as recipes load and as the creative menu fills.
        final IConfigurationBuilder builder = Services.CONFIG.createBuilder(ConfigurationType.NEEDED_AT_REGISTRATION, Constants.MOD_ID + "-common");

        ToolTiers tiers = ToolTiers.get();
        List<String> names = new ArrayList<>();
        for (ToolTier tier : tiers.vanilla()) {
            // The game has its own iron shears.
            if (tier == tiers.iron) {
                continue;
            }
            names.add(tier.getName());
        }
        names.addAll(tiers.extras().keySet());
        this.materials = new MaterialSwitches(builder, "shears", names);

        builder.setup();
    }
}
