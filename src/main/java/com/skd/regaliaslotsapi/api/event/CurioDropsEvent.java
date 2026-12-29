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

package com.skd.regaliaslotsapi.api.event;

import java.util.Collection;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import com.skd.regaliaslotsapi.api.type.capability.IRegaliaSlotsApiItemHandler;

/**
 * This event is fired when an entity's death causes dropped curios to appear.
 *
 * <p>This event is fired whenever an entity dies and drops items in
 * {@link LivingEntity#die(DamageSource)}.
 *
 * <br>{@link #source} contains the DamageSource that caused the drop to occur.
 * <br>{@link #drops} contains the ArrayList of ItemEntity that will be dropped.
 * <br>{@link #recentlyHit} determines whether the entity doing the drop has recently been damaged.
 *
 * <p>This event is fired on the {@link #EVENT}.
 **/
public class CurioDropsEvent extends RegaliaSlotsApiLivingEvent {

  @FunctionalInterface
  public interface Listener {
    void handle(CurioDropsEvent event);
  }

  public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
      listeners -> event -> {
        for (Listener listener : listeners) {
          if (event.isCanceled()) {
            break;
          }
          listener.handle(event);
        }
      });

  private final DamageSource source;
  private final Collection<ItemEntity> drops;
  private final int lootingLevel;
  private final boolean recentlyHit;
  private final IRegaliaSlotsApiItemHandler curioHandler; // Curio handler for the entity
  private boolean canceled;

  public CurioDropsEvent(LivingEntity entity, IRegaliaSlotsApiItemHandler handler,
                         DamageSource source, Collection<ItemEntity> drops, int lootingLevel,
                         boolean recentlyHit) {
    super(entity);
    this.source = source;
    this.drops = drops;
    this.lootingLevel = lootingLevel;
    this.recentlyHit = recentlyHit;
    this.curioHandler = handler;
  }

  public boolean isCanceled() {
    return this.canceled;
  }

  public void setCanceled(boolean canceled) {
    this.canceled = canceled;
  }

  public IRegaliaSlotsApiItemHandler getCurioHandler() {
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
