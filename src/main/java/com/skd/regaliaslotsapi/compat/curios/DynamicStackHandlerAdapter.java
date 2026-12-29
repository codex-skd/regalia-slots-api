package com.skd.regaliaslotsapi.compat.curios;

import javax.annotation.Nonnull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import com.skd.regaliaslotsapi.api.type.inventory.IDynamicStackHandler;

/**
 * Wraps a Regalia {@link IDynamicStackHandler} as the copied Curios
 * {@code top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler}. Reads/writes go
 * straight through to the wrapped handler - this holds no state of its own.
 */
public class DynamicStackHandlerAdapter
    implements top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler {

  private final IDynamicStackHandler delegate;

  public DynamicStackHandlerAdapter(IDynamicStackHandler delegate) {
    this.delegate = delegate;
  }

  public IDynamicStackHandler delegate() {
    return this.delegate;
  }

  @Override
  public void setStackInSlot(int slot, @Nonnull ItemStack stack) {
    this.delegate.setStackInSlot(slot, stack);
  }

  @Nonnull
  @Override
  public ItemStack getStackInSlot(int slot) {
    return this.delegate.getStackInSlot(slot);
  }

  @Override
  public void setPreviousStackInSlot(int slot, @Nonnull ItemStack stack) {
    this.delegate.setPreviousStackInSlot(slot, stack);
  }

  @Override
  public ItemStack getPreviousStackInSlot(int slot) {
    return this.delegate.getPreviousStackInSlot(slot);
  }

  @Override
  public int getSlots() {
    return this.delegate.getSlots();
  }

  @Override
  public void grow(int amount) {
    this.delegate.grow(amount);
  }

  @Override
  public void shrink(int amount) {
    this.delegate.shrink(amount);
  }

  @Nonnull
  @Override
  public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
    return this.delegate.insertItem(slot, stack, simulate);
  }

  @Nonnull
  @Override
  public ItemStack extractItem(int slot, int amount, boolean simulate) {
    return this.delegate.extractItem(slot, amount, simulate);
  }

  @Override
  public int getSlotLimit(int slot) {
    return this.delegate.getSlotLimit(slot);
  }

  @Override
  public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
    return this.delegate.isItemValid(slot, stack);
  }

  @Override
  public int size() {
    return this.delegate.size();
  }

  @Override
  public ItemResource getResource(int index) {
    return this.delegate.getResource(index);
  }

  @Override
  public long getAmountAsLong(int index) {
    return this.delegate.getAmountAsLong(index);
  }

  @Override
  public long getCapacityAsLong(int index, ItemResource resource) {
    return this.delegate.getCapacityAsLong(index, resource);
  }

  @Override
  public boolean isValid(int index, ItemResource resource) {
    return this.delegate.isValid(index, resource);
  }

  @Override
  public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
    return this.delegate.insert(index, resource, amount, transaction);
  }

  @Override
  public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
    return this.delegate.extract(index, resource, amount, transaction);
  }

  @Override
  public void serialize(@Nonnull ValueOutput output) {
    this.delegate.serialize(output);
  }

  @Override
  public void deserialize(@Nonnull ValueInput input) {
    this.delegate.deserialize(input);
  }
}
