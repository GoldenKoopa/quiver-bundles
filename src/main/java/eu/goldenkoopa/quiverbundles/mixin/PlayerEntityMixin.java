/*
 *     Quiver-Bundles - a serverside minecraft mod utilizing bundles as quivers
 *     Copyright (C) 2025 GoldenKoopa
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package eu.goldenkoopa.quiverbundles.mixin;

import eu.goldenkoopa.quiverbundles.BundleUtils;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.RangedWeaponItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.function.Predicate;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {

    @Inject(at = @At("TAIL"), method = "getProjectileType", cancellable = true)
    public void getProjectileType(ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {

        Predicate<ItemStack> predicate = ((RangedWeaponItem) stack.getItem()).getProjectiles();

        PlayerEntity entity = (PlayerEntity) (Object) this;

        Optional<ItemStack> projectileOptional =
                BundleUtils.searchInventoryBundles(entity, predicate);

        if (projectileOptional.isPresent()) {
            cir.setReturnValue(projectileOptional.get());
        }
    }
}
