package com.grim3212.assorted.throwingspears.config;

import com.grim3212.assorted.throwingspears.Constants;
import com.grim3212.assorted.lib.conditions.LibParts;
import com.grim3212.assorted.lib.config.IConfigurationBuilder;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * A switch per material in this mod's config. Off, the material's items leave the creative menu and their recipes stop,
 * through an {@code assortedlib:part_enabled} condition. They stay registered, so anything already in a world is kept.
 */
public class MaterialSwitches {

    // Keyed by tier name.
    private final Map<String, Supplier<Boolean>> enabled = new HashMap<>();

    /** Defines {@code materials.<name>.enabled} for each name. {@code what} is what the comment calls a material's items, such as "hammer". */
    public MaterialSwitches(IConfigurationBuilder builder, String what, Collection<String> names) {
        for (String name : names) {
            Supplier<Boolean> on = builder.defineBoolean("materials." + name + ".enabled", true, "Set this to false to turn off the " + name + " " + what
                    + ". It leaves the creative menu and its recipes stop. Anything already in a world stays. Needs a restart.");
            this.enabled.put(name, on);
            LibParts.register(part(name), on);
        }
    }

    /** The name a material's switch goes by in a recipe's {@code assortedlib:part_enabled} condition. */
    public static String part(String name) {
        return Constants.MOD_ID + "/" + name;
    }

    public boolean isEnabled(String name) {
        return this.enabled.get(name).get();
    }
}
