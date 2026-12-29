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

package top.theillusivec4.curios.api.event;

import java.util.Collection;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.bus.CancellableEventBus;
import net.minecraftforge.eventbus.api.event.characteristic.Cancellable;
import net.minecraftforge.eventbus.api.event.MutableEvent;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

/**
 * This event is fired when an entity's death causes dropped curios to appear.
 *
 * <p>This event is fired whenever an entity dies and drops items in
 * {@link LivingEntity#die(DamageSource)}.
 *
 * <p>This event is fired inside the
 * {@link net.minecraftforge.event.entity.living.LivingDropsEvent}.
 *
 * <br>{@link #source} contains the DamageSource that caused the drop to occur.
 * <br>{@link #drops} contains the ArrayList of ItemEntity that will be dropped.
 * <br>{@link #recentlyHit} determines whether the entity doing the drop has recently been damaged.
 *
 * <p>This event is fired on its own {@link #BUS}.
 **/
public class CurioDropsEvent extends MutableEvent implements LivingEvent, Cancellable {

  public static final CancellableEventBus<CurioDropsEvent> BUS =
      CancellableEventBus.create(CurioDropsEvent.class);

  private final LivingEntity entity;

  private final DamageSource source;
  private final Collection<ItemEntity> drops;
  private final int lootingLevel;
  private final boolean recentlyHit;
  private final ICuriosItemHandler curioHandler; // Curio handler for the entity

  public CurioDropsEvent(LivingEntity entity, ICuriosItemHandler handler, DamageSource source,
                         Collection<ItemEntity> drops, int lootingLevel, boolean recentlyHit) {
    this.entity = entity;
    this.source = source;
    this.drops = drops;
    this.lootingLevel = lootingLevel;
    this.recentlyHit = recentlyHit;
    this.curioHandler = handler;
  }

  @Override
  public LivingEntity getEntity() {
    return this.entity;
  }

  public ICuriosItemHandler getCurioHandler() {
    return this.curioHandler;
  }

  public DamageSource getSource() {
    return this.source;
  }

  public Collection<ItemEntity> getDrops() {
    return this.drops;
  }

  public int getLootingLevel() {
    return this.lootingLevel;
  }

  public boolean isRecentlyHit() {
    return this.recentlyHit;
  }
}
