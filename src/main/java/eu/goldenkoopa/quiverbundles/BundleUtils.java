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

package eu.goldenkoopa.quiverbundles;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BundleItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.apache.commons.lang3.math.Fraction;

import java.util.Optional;
import java.util.function.Predicate;

public class BundleUtils {

    private BundleUtils() {}

    public static Optional<ItemStack> searchInventoryBundles(
            PlayerEntity entity, Predicate<ItemStack> predicate) {

        BundleIterator bundleIterator = getBundleIterator(entity);

        while (bundleIterator.hasNext()) {
            ItemStack itemStack = bundleIterator.next();
            BundleContentsComponent bundleContentsComponent =
                    itemStack.get(DataComponentTypes.BUNDLE_CONTENTS);

            for (int j = 0; j < bundleContentsComponent.size(); j++) {
                ItemStack stackInBundle = bundleContentsComponent.get(j);

                if (predicate.test(stackInBundle)) {
                    return Optional.of(stackInBundle);
                }
            }
        }
        return Optional.empty();
    }

    public static boolean clearEmptyBundleStacks(ItemStack bundle) {
        boolean shouldUpdate = false;

        BundleContentsComponent bundleContentsComponent =
                bundle.get(DataComponentTypes.BUNDLE_CONTENTS);
        for (int i = 0; i < bundleContentsComponent.size(); i++) {
            ItemStack itemStack = bundleContentsComponent.get(i);
            if (!itemStack.isEmpty()) {
                continue;
            }
            BundleContentsComponent.Builder builder =
                    new BundleContentsComponent.Builder(bundleContentsComponent);

            // recreate log from BundleContentsComponent$Builder removeSelected() without
            // selection
            ItemStack stackCopy = builder.stacks.remove(i).copy();
            builder.occupancy =
                    builder.occupancy.subtract(
                            BundleContentsComponent.getOccupancy(stackCopy)
                                    .multiplyBy(Fraction.getFraction(stackCopy.getCount(), 1)));
            bundle.set(DataComponentTypes.BUNDLE_CONTENTS, builder.build());
            shouldUpdate = true;
        }
        return shouldUpdate;
    }

    public static BundleIterator getBundleIterator(PlayerEntity playerEntity) {
        return getBundleIterator(playerEntity.getInventory());
    }

    public static BundleIterator getBundleIterator(PlayerInventory inventory) {
        return new BundleIterator(inventory);
    }

    public static boolean isBundle(ItemStack itemStack) {
        return isBundle(itemStack.getItem());
    }

    public static boolean isBundle(Item item) {
        return item instanceof BundleItem;
    }
}
