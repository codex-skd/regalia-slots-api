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
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.common.inventory;

import java.util.function.Function;
import javax.annotation.Nonnull;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.items.ItemStackHandler;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.event.CurioCanEquipEvent;
import com.skd.regaliaslotsapi.api.event.CurioCanUnequipEvent;
import com.skd.regaliaslotsapi.api.type.inventory.IDynamicStackHandler;

public class DynamicStackHandler extends ItemStackHandler implements IDynamicStackHandler {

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
  public void setSize(int size) {
    super.setSize(size);
    this.previousStacks = NonNullList.withSize(Math.max(0, size), ItemStack.EMPTY);
  }

  @Override
  public CompoundTag serializeNBT(HolderLookup.Provider provider) {
    CompoundTag nbt = super.serializeNBT(provider);
    nbt.putInt("Size", this.stacks.size());
    return nbt;
  }

  /**
   * Forge neither stores nor restores the size and ignores the stacks that do not fit, so a handler
   * created with one slot used to lose every other stack.
   */
  @Override
  public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
    int size = nbt.contains("Size", Tag.TAG_INT) ? nbt.getInt("Size") : this.stacks.size();
    ListTag items = nbt.getList("Items", Tag.TAG_COMPOUND);

    // Data saved before the size was stored still has the index of every stack.
    for (int i = 0; i < items.size(); i++) {
      size = Math.max(size, (items.getCompound(i).getByte("Slot") & 255) + 1);
    }
    this.setSize(size);
    super.deserializeNBT(provider, nbt);
  }

  @Override
  protected void onContentsChanged(int slot) {
    if (this.contentsChangedListener != null) {
      this.contentsChangedListener.run();
    }
  }

  @Override
  public void setPreviousStackInSlot(int slot, @Nonnull ItemStack stack) {
    this.validateSlotIndex(slot);
    this.previousStacks.set(slot, stack);
    this.onContentsChanged(slot);
  }

  @Nonnull
  @Override
  public ItemStack getPreviousStackInSlot(int slot) {
    this.validateSlotIndex(slot);
    return this.previousStacks.get(slot);
  }

  @Override
  public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
    SlotContext ctx = ctxBuilder.apply(slot);
    boolean canEquip = (RegaliaSlotsApi.isStackValid(ctx, stack) &&
        RegaliaSlotsApi.getCurio(stack).map(curio -> curio.canEquip(ctx)).orElse(true) &&
        super.isItemValid(slot, stack));
    CurioCanEquipEvent event = new CurioCanEquipEvent(stack, ctx, canEquip ? 1 : 2);
    MinecraftForge.EVENT_BUS.post(event);
    return event.getEquipResult() != 2;
  }

  @Override
  public @Nonnull ItemStack extractItem(int slot, int amount, boolean simulate) {
    ItemStack existing = this.stacks.get(slot);
    SlotContext ctx = ctxBuilder.apply(slot);
    CurioCanUnequipEvent unequipEvent = new CurioCanUnequipEvent(existing, ctx);
    MinecraftForge.EVENT_BUS.post(unequipEvent);
    int result = unequipEvent.getUnequipResult();

    if (result == 2) {
      return ItemStack.EMPTY;
    }
    boolean isCreative = ctx.entity() instanceof Player player && player.isCreative();

    if (result == 1 ||
        ((existing.isEmpty() || isCreative ||
            !EnchantmentHelper.has(existing, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) &&
            RegaliaSlotsApi.getCurio(existing).map(curio -> curio.canUnequip(ctx)).orElse(true))) {
      return super.extractItem(slot, amount, simulate);
    }
    return ItemStack.EMPTY;
  }

  @Override
  public void grow(int amount) {
    this.stacks = getResizedList(this.stacks.size() + amount, this.stacks);
    this.previousStacks = getResizedList(this.previousStacks.size() + amount, this.previousStacks);
  }

  @Override
  public void shrink(int amount) {
    this.stacks = getResizedList(this.stacks.size() - amount, this.stacks);
    this.previousStacks = getResizedList(this.previousStacks.size() - amount, this.previousStacks);
  }

  private static NonNullList<ItemStack> getResizedList(int size, NonNullList<ItemStack> stacks) {
    NonNullList<ItemStack> newList = NonNullList.withSize(Math.max(0, size), ItemStack.EMPTY);

    for (int i = 0; i < newList.size() && i < stacks.size(); i++) {
      newList.set(i, stacks.get(i));
    }
    return newList;
  }
}
