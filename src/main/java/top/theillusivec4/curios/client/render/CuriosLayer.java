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

package top.theillusivec4.curios.client.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * Binary-compatibility shim so third-party mods (e.g. Epic Fight) that reference Curios' internal
 * render layer class resolve it and find it on entity renderers. This is the layer actually
 * registered on renderers; it extends {@link top.theillusivec4.curios.client.CuriosLayer} (the
 * Curios 26.x path, used by e.g. Artifacts) so both paths match with {@code instanceof}.
 */
public class CuriosLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>>
    extends top.theillusivec4.curios.client.CuriosLayer<S, M> {

  public CuriosLayer(RenderLayerParent<S, M> renderer, EntityRendererProvider.Context context) {
    super(renderer, context);
  }
}
