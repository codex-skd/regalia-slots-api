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
 */

package top.theillusivec4.curios.client;

import com.skd.regaliaslotsapi.client.RegaliaSlotsApiLayer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * Binary-compatibility shim at the package path used by the real Curios for Minecraft 26.x
 * ({@code top.theillusivec4.curios.client.CuriosLayer}), so third-party mods (e.g. Artifacts)
 * resolve it. The legacy {@code client.render.CuriosLayer} extends this class, so an
 * {@code instanceof} check against either path matches the layer Regalia registers.
 */
public class CuriosLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>>
    extends RegaliaSlotsApiLayer<S, M> {

  public CuriosLayer(RenderLayerParent<S, M> renderer, EntityRendererProvider.Context context) {
    super(renderer, context);
  }
}
