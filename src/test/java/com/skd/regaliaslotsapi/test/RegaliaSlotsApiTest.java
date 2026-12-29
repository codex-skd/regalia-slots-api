package com.skd.regaliaslotsapi.test;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.type.capability.ICurioItem;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.common.Mod;

@Mod(RegaliaSlotsApiTest.MODID)
public class RegaliaSlotsApiTest {

  public static final String MODID = "regalia_slots_api_test";

  public RegaliaSlotsApiTest() {
    RegaliaSlotsApi.registerCurio(Items.NETHER_STAR, new ICurioItem() {
      @Override
      public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(
          SlotContext slotContext, ResourceLocation id, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = LinkedHashMultimap.create();
        modifiers.put(Attributes.ATTACK_DAMAGE,
            new AttributeModifier(id, 4.0, AttributeModifier.Operation.ADD_VALUE));
        return modifiers;
      }
    });
  }
}
