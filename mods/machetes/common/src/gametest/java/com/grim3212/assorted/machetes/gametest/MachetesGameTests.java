package com.grim3212.assorted.machetes.gametest;

import com.grim3212.assorted.machetes.Constants;
import com.grim3212.assorted.lib.test.CommonTests;
import net.minecraft.gametest.framework.GameTestHelper;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Automated in-world checks for Assorted Machetes. The tests live in small {@code <Feature>Tests} classes;
 * this only lists them. Each name needs a matching {@code data/assortedmachetes/test_instance/<name>.json}.
 */
public final class MachetesGameTests {

    private MachetesGameTests() {
    }

    /** Every test in this mod, named once, so both loaders register the same set. */
    public static void forEach(BiConsumer<String, Consumer<GameTestHelper>> out) {
        AssetTests.register(out);
        CrossLoaderDataTests.register(out);
        AliasTests.register(out);
        MigrationTests.register(out);
        MacheteTests.register(out);
        FamilyTests.register(out);
        MaterialSwitchTests.register(out);
        CommonTests.register(out, Constants.MOD_ID);
    }
}
