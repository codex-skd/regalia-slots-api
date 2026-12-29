/*
 * Copyright (c) 2018-2024 C4
 *
 * This file is part of Curios, a mod made for Minecraft.
 *
 * Curios is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Curios is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 * COMPAT NOTE: Binary-compatibility adapter for third-party mods that still
 * implement the Curios API {@code ICurioItem} interface. Delegates to the
 * parallel Regalia implementation via the wrapped delegate.
 */

package com.skd.regaliaslotsapi.compat.curios;

import com.google.common.collect.Multimap;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.type.capability.ICurio;
import com.skd.regaliaslotsapi.api.type.capability.ICurioItem;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import org.jetbrains.annotations.ApiStatus;

public final class CuriosCurioItemAdapter implements ICurioItem {

  private final top.theillusivec4.curios.api.type.capability.ICurioItem delegate;

  private CuriosCurioItemAdapter(top.theillusivec4.curios.api.type.capability.ICurioItem delegate) {
    this.delegate = delegate;
  }

  public static ICurioItem wrap(Object curio) {
    if (curio instanceof ICurioItem skdCurio) {
      return skdCurio;
    }
    return new CuriosCurioItemAdapter(
        (top.theillusivec4.curios.api.type.capability.ICurioItem) curio);
  }

  private static top.theillusivec4.curios.api.SlotContext toCurios(SlotContext ctx) {
    return new top.theillusivec4.curios.api.SlotContext(
        ctx.identifier(), ctx.entity(), ctx.index(), ctx.cosmetic(), ctx.visible());
  }

  @Override
  public boolean hasCurioCapability(ItemStack stack) {
    return this.delegate.hasCurioCapability(stack);
  }

  @Override
  public void curioTick(SlotContext slotContext, ItemStack stack) {
    this.delegate.curioTick(toCurios(slotContext), stack);
  }

  @Override
  public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
    this.delegate.onEquip(toCurios(slotContext), prevStack, stack);
  }

  @Override
  public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
    this.delegate.onUnequip(toCurios(slotContext), newStack, stack);
  }

  @Override
  public boolean canEquip(SlotContext slotContext, ItemStack stack) {
    return this.delegate.canEquip(toCurios(slotContext), stack);
  }

  @Override
  public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
    return this.delegate.canUnequip(toCurios(slotContext), stack);
  }

  @Override
  public List<Component> getSlotsTooltip(List<Component> tooltips, Item.TooltipContext context,
                                         ItemStack stack) {
    return this.delegate.getSlotsTooltip(tooltips, context, stack);
  }

  @Deprecated(forRemoval = true, since = "1.22")
  @Override
  public List<Component> getSlotsTooltip(List<Component> tooltips, ItemStack stack) {
    return this.delegate.getSlotsTooltip(tooltips, stack);
  }

  @Override
  public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(
      SlotContext slotContext, ResourceLocation id, ItemStack stack) {
    return this.delegate.getAttributeModifiers(toCurios(slotContext), id, stack);
  }

  @Deprecated(forRemoval = true, since = "1.21")
  @Override
  public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(
      SlotContext slotContext, UUID uuid, ItemStack stack) {
    return this.delegate.getAttributeModifiers(toCurios(slotContext), uuid, stack);
  }

  @Override
  public void onEquipFromUse(SlotContext slotContext, ItemStack stack) {
    this.delegate.onEquipFromUse(toCurios(slotContext), stack);
  }

  @Nonnull
  @Override
  public ICurio.SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
    top.theillusivec4.curios.api.type.capability.ICurio.SoundInfo curios =
        this.delegate.getEquipSound(toCurios(slotContext), stack);
    return new ICurio.SoundInfo(curios.soundEvent(), curios.volume(), curios.pitch());
  }

  @Override
  public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
    return this.delegate.canEquipFromUse(toCurios(slotContext), stack);
  }

  @Override
  public void curioBreak(SlotContext slotContext, ItemStack stack) {
    this.delegate.curioBreak(toCurios(slotContext), stack);
  }

  @Override
  public boolean canSync(SlotContext slotContext, ItemStack stack) {
    return this.delegate.canSync(toCurios(slotContext), stack);
  }

  @Nonnull
  @Override
  public CompoundTag writeSyncData(SlotContext slotContext, ItemStack stack) {
    return this.delegate.writeSyncData(toCurios(slotContext), stack);
  }

  @Override
  public void readSyncData(SlotContext slotContext, CompoundTag compound, ItemStack stack) {
    this.delegate.readSyncData(toCurios(slotContext), compound, stack);
  }

  @Nonnull
  @Override
  public ICurio.DropRule getDropRule(SlotContext slotContext, DamageSource source,
                                     boolean recentlyHit, ItemStack stack) {
    return ICurio.DropRule.valueOf(
        this.delegate.getDropRule(toCurios(slotContext), source, recentlyHit, stack).name());
  }

  @Deprecated(forRemoval = true, since = "1.21.1")
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  @Nonnull
  @Override
  public ICurio.DropRule getDropRule(SlotContext slotContext, DamageSource source,
                                     int lootingLevel, boolean recentlyHit, ItemStack stack) {
    return ICurio.DropRule.valueOf(
        this.delegate.getDropRule(toCurios(slotContext), source, lootingLevel, recentlyHit, stack)
            .name());
  }

  @Override
  public List<Component> getAttributesTooltip(List<Component> tooltips, Item.TooltipContext context,
                                              ItemStack stack) {
    return this.delegate.getAttributesTooltip(tooltips, context, stack);
  }

  @Deprecated(forRemoval = true, since = "1.22")
  @Override
  public List<Component> getAttributesTooltip(List<Component> tooltips, ItemStack stack) {
    return this.delegate.getAttributesTooltip(tooltips, stack);
  }

  @Override
  public int getFortuneLevel(SlotContext slotContext, LootContext lootContext, ItemStack stack) {
    return this.delegate.getFortuneLevel(toCurios(slotContext), lootContext, stack);
  }

  @Override
  public int getLootingLevel(SlotContext slotContext, @Nullable LootContext lootContext,
                             ItemStack stack) {
    return this.delegate.getLootingLevel(toCurios(slotContext), lootContext, stack);
  }

  @Override
  public boolean makesPiglinsNeutral(SlotContext slotContext, ItemStack stack) {
    return this.delegate.makesPiglinsNeutral(toCurios(slotContext), stack);
  }

  @Override
  public boolean canWalkOnPowderedSnow(SlotContext slotContext, ItemStack stack) {
    return this.delegate.canWalkOnPowderedSnow(toCurios(slotContext), stack);
  }

  @Override
  public boolean isEnderMask(SlotContext slotContext, EnderMan enderMan, ItemStack stack) {
    return this.delegate.isEnderMask(toCurios(slotContext), enderMan, stack);
  }
}
