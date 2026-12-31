package com.grim3212.assorted.gearsets.gametest;

import com.google.gson.JsonParser;
import com.grim3212.assorted.gearsets.Constants;
import com.grim3212.assorted.gearsets.common.item.GearSetsItems;
import com.grim3212.assorted.gearsets.config.GearSetsConfig;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** A world saved when this was all one mod, Assorted Tools, still has these items and entities in it. */
final class AliasTests {

    private AliasTests() {
    }

    static void register(BiConsumer<String, Consumer<GameTestHelper>> out) {
        out.accept("assortedtools_ids_still_load", AliasTests::assortedtoolsIdsStillLoad);
        out.accept("dropped_sets_load_as_vanilla", AliasTests::droppedSetsLoadAsVanilla);
    }

    /** Copper gear saved while this mod still added its own, under either of the ids it has had. */
    private static void droppedSetsLoadAsVanilla(GameTestHelper helper) {
        for (String name : GearSetsConfig.VANILLA_SETS) {
            helper.assertFalse(GearSetsItems.MATERIALS.containsKey(name), "the game has its own " + name + " set, and this mod still adds one");

            for (String piece : GearSetsItems.PIECES) {
                Item vanilla = BuiltInRegistries.ITEM.getOptional(Identifier.withDefaultNamespace(name + "_" + piece)).orElse(null);
                helper.assertTrue(vanilla != null, "the game has no " + name + "_" + piece + " for the old one to become");

                for (String namespace : List.of(Constants.MOD_ID, Constants.FAMILY_ID)) {
                    Identifier old = Identifier.fromNamespaceAndPath(namespace, name + "_" + piece);
                    ItemStack stack = ItemStack.CODEC.parse(helper.getLevel().registryAccess().createSerializationContext(JsonOps.INSTANCE),
                            JsonParser.parseString("{\"id\": \"" + old + "\", \"count\": 1}")).getOrThrow();
                    helper.assertTrue(stack.is(vanilla), "a stack saved as " + old + " reads back as " + stack);
                }
            }
        }
        helper.succeed();
    }

    private static void assortedtoolsIdsStillLoad(GameTestHelper helper) {
        BuiltInRegistries.ITEM.entrySet().stream().filter(entry -> entry.getKey().identifier().getNamespace().equals(Constants.MOD_ID)).forEach(entry -> {
            Identifier old = old(entry.getKey().identifier());
            ItemStack stack = ItemStack.CODEC.parse(helper.getLevel().registryAccess().createSerializationContext(JsonOps.INSTANCE),
                    JsonParser.parseString("{\"id\": \"" + old + "\", \"count\": 1}")).getOrThrow();
            helper.assertTrue(stack.is(entry.getValue()), "a stack saved as " + old + " reads back as " + stack);
        });

        BuiltInRegistries.ENTITY_TYPE.entrySet().stream().filter(entry -> entry.getKey().identifier().getNamespace().equals(Constants.MOD_ID)).forEach(entry -> {
            // The id a chunk saved an entity under, read back the way the world reads it.
            CompoundTag saved = new CompoundTag();
            saved.putString("id", old(entry.getKey().identifier()).toString());
            ProblemReporter.Collector problems = new ProblemReporter.Collector();
            helper.assertValueEqual(EntityType.by(TagValueInput.create(problems, helper.getLevel().registryAccess(), saved)).orElse(null), entry.getValue(),
                    "the entity saved as " + old(entry.getKey().identifier()));
        });
        helper.succeed();
    }

    private static Identifier old(Identifier id) {
        return Identifier.fromNamespaceAndPath(Constants.FAMILY_ID, id.getPath());
    }
}
