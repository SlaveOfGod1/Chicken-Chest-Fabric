package com.chickenchest;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.SimpleContainer;

public class ChickenChestDummyContainer extends SimpleContainer {
	public ChickenChestDummyContainer(int size) {
		super(size);
	}

	/**
	 * Creates a snapshot of the player's full inventory in the same order as the
	 * 4-row chest UI: the 27 main inventory slots followed by the 9 hotbar slots.
	 */
	public static ChickenChestDummyContainer copyingPlayerInventory(Inventory playerInventory) {
		ChickenChestDummyContainer container = new ChickenChestDummyContainer(ChickenChestMenu.CONTAINER_SLOTS);

		for (int i = 0; i < 27; i++) {
			container.setItem(i, playerInventory.getItem(i + 9).copy());
		}

		for (int i = 0; i < 9; i++) {
			container.setItem(27 + i, playerInventory.getItem(i).copy());
		}

		return container;
	}
}
