package com.skd.regaliaslotsapi.test.data;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.crafting.conditions.FalseCondition;
import net.minecraftforge.common.crafting.conditions.TrueCondition;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiDataProvider;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiTags;
import com.skd.regaliaslotsapi.api.common.DropRule;
import com.skd.regaliaslotsapi.api.type.data.ISlotData;
import com.skd.regaliaslotsapi.test.common.RegaliaSlotsApiTestRegistry;

public class RegaliaSlotsApiTestProvider extends RegaliaSlotsApiDataProvider {

  public RegaliaSlotsApiTestProvider(
      String modId,
      PackOutput output,
      CompletableFuture<HolderLookup.Provider> registries) {
    super(modId, output, registries);
  }

  @Override
  public void generate(HolderLookup.Provider registries) {
    this.createSlot("never_slot")
        .size(4)
        .dropRule(DropRule.ALWAYS_KEEP)
        .operation("ADD")
        .addCosmetic(true)
        .addCondition(FalseCondition.INSTANCE);

    ISlotData testSlot = this.createSlot("slot_from_slots").size(2);
    this.tag(testSlot).add(key(Items.DIAMOND));

    this.tag(RegaliaSlotsApiTags.HANDS)
        .add(key(RegaliaSlotsApiTestRegistry.KNUCKLES.get()));
    this.tag(RegaliaSlotsApiTags.NECKLACE)
        .add(key(RegaliaSlotsApiTestRegistry.AMULET.get()));
    this.tag(RegaliaSlotsApiTags.RING)
        .add(key(RegaliaSlotsApiTestRegistry.RING.get()));
    this.tag(RegaliaSlotsApiTags.HEAD)
        .add(key(RegaliaSlotsApiTestRegistry.CROWN.get()));

    this.createEntities("test_entities")
        .addPlayer()
        .addEntities(EntityTypes.WITHER_SKELETON)
        .addAllPresetSlots()
        .addSlots("inline_from_entities")
        .addSlots(this.getSlot("slot_from_entities").size(3))
        .addCondition(TrueCondition.INSTANCE);
  }

  private static ResourceKey<Item> key(Item item) {
    return BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow();
  }
}
