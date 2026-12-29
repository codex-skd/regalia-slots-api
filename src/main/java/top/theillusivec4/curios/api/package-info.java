/**
 * Verbatim copy of the upstream Curios API ({@code top.theillusivec4.curios.api}).
 * <p>
 * This tree is not a leftover of the rebrand: it is intentional residue kept for binary
 * compatibility with third-party mods compiled against the real Curios mod (package
 * {@code top.theillusivec4.curios.api}, mod id {@code curios}). Every file here, except this
 * marker, is copied unmodified from upstream Curios
 * {@code 17.0.0-beta.3+26.3} (branch {@code 26.x}, commit {@code d5ecacf}) and keeps its original
 * LGPL-3.0-or-later header. Do not delete or refactor it as if it were Regalia code.
 * <p>
 * Two files that upstream 17.0.0 removed are intentionally still present because they are
 * binary-compatibility shims for mods built against Curios 16.x: {@code CuriosTooltip} and
 * {@code client/CuriosRendererRegistry}. They are deprecated upstream and are not referenced by
 * the rest of the copied API.
 * <p>
 * See {@code com.skd.regaliaslotsapi.compat.curios} for the adapters that back this API with
 * Regalia's own slot implementation.
 */
package top.theillusivec4.curios.api;
