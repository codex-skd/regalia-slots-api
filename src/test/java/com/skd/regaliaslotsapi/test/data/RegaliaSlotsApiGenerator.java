package com.skd.regaliaslotsapi.test.data;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiTriggers;
import com.skd.regaliaslotsapi.api.SlotPredicate;
import com.skd.regaliaslotsapi.test.RegaliaSlotsApiTest;

public class RegaliaSlotsApiGenerator extends AdvancementSubProvider {

  public RegaliaSlotsApiGenerator(BootstrapContext<Advancement> output) {
    super(output);
  }

  @Override
  public void generate() {
    HolderGetter<Biome> biomes = this.output.lookup(Registries.BIOME);
    Advancement.Builder.advancement()
        .addCriterion("test",
                      RegaliaSlotsApiTriggers.equip()
                          .withItem(ItemPredicate.Builder.item()
                                        .of(BuiltInRegistries.ITEM, Items.DIAMOND))
                          .withLocation(LocationPredicate.Builder.location()
                                            .setBiomes(HolderSet.direct(
                                                biomes.getOrThrow(Biomes.BADLANDS))))
                          .withSlot(SlotPredicate.Builder.slot()
                                        .of("ring", "necklace")
                                        .withIndex(MinMaxBounds.Ints.between(0, 10)))
                          .build())
        .save(this.output, Identifier.fromNamespaceAndPath(RegaliaSlotsApiTest.MODID, "test").toString());
  }
}
