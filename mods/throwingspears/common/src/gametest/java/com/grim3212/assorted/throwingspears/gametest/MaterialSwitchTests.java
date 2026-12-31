package com.grim3212.assorted.throwingspears.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grim3212.assorted.throwingspears.Constants;
import com.grim3212.assorted.throwingspears.config.MaterialSwitches;
import com.grim3212.assorted.throwingspears.common.item.ThrowingSpearsItems;
import com.grim3212.assorted.lib.conditions.LibParts;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.Item;

import java.io.IOException;
import java.io.Reader;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Each material's switch in the config: there is one, it is on, and every recipe of the material is conditioned on it. */
final class MaterialSwitchTests {

    private MaterialSwitchTests() {
    }

    static void register(BiConsumer<String, Consumer<GameTestHelper>> out) {
        out.accept("every_material_can_be_turned_off", MaterialSwitchTests::everyMaterialCanBeTurnedOff);
    }

    private static void everyMaterialCanBeTurnedOff(GameTestHelper helper) {
        // Each crafted item and the material it is made of.
        Map<Item, String> materials = new LinkedHashMap<>();
        ThrowingSpearsItems.spears().forEach(item -> materials.put(item, item.getToolTier().getName()));

        // getResource, not the recipe manager: a recipe whose material tag is empty is not loaded.
        Map<ResourceLocation, Resource> files = helper.getLevel().getServer().getResourceManager()
                .listResources("recipe", id -> id.getNamespace().equals(Constants.MOD_ID) && id.getPath().endsWith(".json"));

        materials.forEach((item, material) -> {
            String part = MaterialSwitches.part(material);
            helper.assertTrue(LibParts.isRegistered(part), material + " has no switch");
            helper.assertTrue(LibParts.isEnabled(part), material + " is off by default");

            String path = BuiltInRegistries.ITEM.getKey(item).getPath();
            int checked = 0;
            // The recipe, its mirror and the netherite upgrade, whichever of them this mod has.
            for (String recipe : List.of(path, path + "_alt", path + "_smithing")) {
                ResourceLocation file = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "recipe/" + recipe + ".json");
                Resource resource = files.get(file);
                if (resource == null) {
                    continue;
                }

                try (Reader reader = resource.openAsReader()) {
                    JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                    for (String key : List.of("neoforge:conditions", "fabric:load_conditions")) {
                        helper.assertTrue(json.has(key) && json.getAsJsonArray(key).toString().contains("\"part\":\"" + part + "\""), recipe + " ignores the " + material + " switch in " + key);
                    }
                } catch (IOException e) {
                    throw new GameTestAssertException("could not read " + file + ": " + e);
                }
                checked++;
            }
            helper.assertTrue(checked > 0, "no recipe for " + path);
        });

        helper.succeed();
    }
}
