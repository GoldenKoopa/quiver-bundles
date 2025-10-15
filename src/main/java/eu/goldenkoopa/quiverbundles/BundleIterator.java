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

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class BundleIterator implements Iterator<ItemStack> {
    private PlayerInventory inventory;
    private int currentIndex = 0;
    private ItemStack nextElement;

    public BundleIterator(PlayerInventory inventory) {
        this.inventory = inventory;
    }

    public void search() {
        while (currentIndex < inventory.size()) {
            ItemStack itemStack = inventory.getStack(currentIndex);
            currentIndex++;
            if (BundleUtils.isBundle(itemStack)) {
                nextElement = itemStack;
                break;
            }
        }
    }

    @Override
    public boolean hasNext() {
        if (nextElement != null) {
            return true;
        }
        if (currentIndex >= inventory.size()) {
            return false;
        }
        search();
        return nextElement != null;
    }

    @Override
    public ItemStack next() {
        if (nextElement == null) {
            search();
        }

        if (nextElement == null) {
            throw new NoSuchElementException();
        }
        ItemStack element = nextElement;
        nextElement = null;
        return element;
    }
}
