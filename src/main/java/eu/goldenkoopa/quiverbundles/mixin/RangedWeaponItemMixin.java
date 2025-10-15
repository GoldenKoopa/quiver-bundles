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

import com.llamalad7.mixinextras.sugar.Local;

import eu.goldenkoopa.quiverbundles.BundleIterator;
import eu.goldenkoopa.quiverbundles.BundleUtils;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.RangedWeaponItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(RangedWeaponItem.class)
public class RangedWeaponItemMixin {

    @Inject(method = "getProjectile", at = @At("TAIL"))
    private static void getProjectile(
            ItemStack stack,
            ItemStack projectileStack,
            LivingEntity shooter,
            boolean multishot,
            CallbackInfoReturnable<ItemStack> cir) {

        if (!(shooter instanceof PlayerEntity playerEntity)) {
            return;
        }

        playerEntity.getInventory().markDirty();
        sendClientUpdate(playerEntity);
    }

    @Inject(
            method = "getProjectile",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/entity/player/PlayerInventory;removeOne(Lnet/minecraft/item/ItemStack;)V",
                            shift = At.Shift.BEFORE),
            cancellable = true,
            locals = LocalCapture.CAPTURE_FAILHARD)
    private static void getProjectile2(
            ItemStack stack,
            ItemStack projectileStack,
            LivingEntity shooter,
            boolean multishot,
            CallbackInfoReturnable<ItemStack> cir,
            @Local(ordinal = 2) ItemStack itemStack,
            @Local PlayerEntity playerEntity) {

        BundleIterator iterator = BundleUtils.getBundleIterator(playerEntity);
        while (iterator.hasNext()) {
            ItemStack inventoryItemStack = iterator.next();

            if (BundleUtils.clearEmptyBundleStacks(inventoryItemStack)) {
                sendClientUpdate(playerEntity);
            }
        }
    }

    private static void sendClientUpdate(PlayerEntity playerEntity) {
        if (playerEntity.currentScreenHandler != null) {
            playerEntity.currentScreenHandler.updateToClient();
        }
    }
}
