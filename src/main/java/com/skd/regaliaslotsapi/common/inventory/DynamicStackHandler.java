/*
 * Copyright (c) 2018-2024 C4
 *
 * This file is part of RegaliaSlotsApi, a mod made for Minecraft.
 *
 * RegaliaSlotsApi is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * RegaliaSlotsApi is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with RegaliaSlotsApi.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.common.inventory;

import java.util.Objects;
import java.util.function.Function;
import javax.annotation.Nonnull;
import net.minecraft.core.NonNullList;
import net.minecraft.util.TriState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.event.CurioCanEquipEvent;
import com.skd.regaliaslotsapi.api.event.CurioCanUnequipEvent;
import com.skd.regaliaslotsapi.api.type.inventory.IDynamicStackHandler;

public class DynamicStackHandler extends ItemStacksResourceHandler implements IDynamicStackHandler {

  protected NonNullList<ItemStack> previousStacks;
  protected Function<Integer, SlotContext> ctxBuilder;
  private final Runnable contentsChangedListener;

  public DynamicStackHandler(int size, Function<Integer, SlotContext> ctxBuilder) {
    this(size, ctxBuilder, null);
  }

  public DynamicStackHandler(int size, Function<Integer, SlotContext> ctxBuilder,
                             Runnable contentsChangedListener) {
    super(size);
    this.previousStacks = NonNullList.withSize(size, ItemStack.EMPTY);
    this.ctxBuilder = ctxBuilder;
    this.contentsChangedListener = contentsChangedListener;
  }

  @Override
  protected void onContentsChanged(int slot, ItemStack previousContents) {
    super.onContentsChanged(slot, previousContents);

    if (this.contentsChangedListener != null) {
      this.contentsChangedListener.run();
    }
  }

  @Override
  public void setStackInSlot(int slot, @Nonnull ItemStack stack) {
    Objects.checkIndex(slot, this.size());
    ItemStack previous = this.stacks.set(slot, stack);
    this.onContentsChanged(slot, previous);
  }

  @Nonnull
  @Override
  public ItemStack getStackInSlot(int slot) {
    Objects.checkIndex(slot, this.size());
    return this.stacks.get(slot);
  }

  @Override
  public void setPreviousStackInSlot(int slot, @Nonnull ItemStack stack) {
    Objects.checkIndex(slot, this.size());
    this.previousStacks.set(slot, stack);

    if (this.contentsChangedListener != null) {
      this.contentsChangedListener.run();
    }
  }

  @Override
  public ItemStack getPreviousStackInSlot(int slot) {
    Objects.checkIndex(slot, this.size());
    return this.previousStacks.get(slot);
  }

  @Override
  public int getSlots() {
    return this.size();
  }

  @Override
  public boolean isValid(int index, ItemResource resource) {
    ItemStack stack = resource.toStack();
    SlotContext ctx = this.ctxBuilder.apply(index);
    boolean originalResult = (RegaliaSlotsApi.isStackValid(ctx, stack)
        && RegaliaSlotsApi.getCurio(stack).map(curio -> curio.canEquip(ctx)).orElse(true));
    CurioCanEquipEvent equipEvent = new CurioCanEquipEvent(stack, ctx, originalResult);
    NeoForge.EVENT_BUS.post(equipEvent);
    TriState result = equipEvent.getEquipResult();
    return (result == TriState.DEFAULT && originalResult) || result == TriState.TRUE;
  }

  @Override
  public int extract(int index, ItemResource resource, int amount,
                     TransactionContext transaction) {
    ItemStack existing = this.getStackInSlot(index);
    SlotContext ctx = this.ctxBuilder.apply(index);
    boolean isCreative = ctx.entity() instanceof Player player && player.isCreative();
    boolean originalResult = (existing.isEmpty()
        || isCreative
        || !EnchantmentHelper.has(existing, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE))
        && RegaliaSlotsApi.getCurio(existing).map(curio -> curio.canUnequip(ctx)).orElse(true);
    CurioCanUnequipEvent unequipEvent = new CurioCanUnequipEvent(existing, ctx, originalResult);
    NeoForge.EVENT_BUS.post(unequipEvent);
    TriState result = unequipEvent.getUnequipResult();

    if ((result == TriState.DEFAULT && originalResult) || result == TriState.TRUE) {
      return super.extract(index, resource, amount, transaction);
    }
    return 0;
  }

  @Override
  public void grow(int amount) {
    NonNullList<ItemStack> newStacks = getResizedList(this.stacks.size() + amount, this.stacks);
    this.previousStacks = getResizedList(this.previousStacks.size() + amount, this.previousStacks);
    this.setStacks(newStacks);
  }

  @Override
  public void shrink(int amount) {
    NonNullList<ItemStack> newStacks = getResizedList(this.stacks.size() - amount, this.stacks);
    this.previousStacks = getResizedList(this.previousStacks.size() - amount, this.previousStacks);
    this.setStacks(newStacks);
  }

  private static NonNullList<ItemStack> getResizedList(int size, NonNullList<ItemStack> stacks) {
    NonNullList<ItemStack> newList = NonNullList.withSize(Math.max(0, size), ItemStack.EMPTY);

    for (int i = 0; i < newList.size() && i < stacks.size(); i++) {
      newList.set(i, stacks.get(i));
    }
    return newList;
  }
}
