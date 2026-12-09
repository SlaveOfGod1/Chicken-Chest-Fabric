package com.chickenchest;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ChickenChestMenu extends AbstractContainerMenu {
	private static final int CONTAINER_ROWS = 4;
	public static final int CONTAINER_SLOTS = CONTAINER_ROWS * 9;

	private static final int PLAYER_SLOTS_START = CONTAINER_SLOTS;
	private static final int PLAYER_SLOTS_END = PLAYER_SLOTS_START + 27;

	private static final int CHEST_SLOT_Y = 18;
	private static final int PLAYER_INVENTORY_Y = 104;
	private static final int HOTBAR_Y = 162;

	private final ChickenChestDummyContainer container;

	public ChickenChestMenu(int syncId, Inventory playerInventory) {
		this(syncId, playerInventory, new ChickenChestDummyContainer(CONTAINER_SLOTS));
	}

	public ChickenChestMenu(int syncId, Inventory playerInventory, ChickenChestDummyContainer container) {
		super(ChickenChestMod.CHICKEN_CHEST_MENU, syncId);
		this.container = container;
		container.startOpen(playerInventory.player);

		for (int row = 0; row < CONTAINER_ROWS; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new ReadOnlySlot(container, col + row * 9, 8 + col * 18, CHEST_SLOT_Y + row * 18));
			}
		}

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, PLAYER_INVENTORY_Y + row * 18));
			}
		}

		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(playerInventory, col, 8 + col * 18, HOTBAR_Y));
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	/**
	 * The top section is a snapshot of the player's inventory. Items may be taken
	 * out of it (like the original mod), but nothing can be inserted, so items
	 * cannot be lost when the snapshot is discarded on close.
	 */
	private static class ReadOnlySlot extends Slot {
		ReadOnlySlot(Container container, int slot, int x, int y) {
			super(container, slot, x, y);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return false;
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = this.slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}

		ItemStack slotStack = slot.getItem();
		ItemStack result = slotStack.copy();

		if (index < CONTAINER_SLOTS) {
			// Taking from the snapshot moves the item into the player's inventory.
			if (!this.moveItemStackTo(slotStack, PLAYER_SLOTS_START, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (index < PLAYER_SLOTS_END) {
			if (!this.moveItemStackTo(slotStack, PLAYER_SLOTS_END, this.slots.size(), false)) {
				return ItemStack.EMPTY;
			}
		} else {
			if (!this.moveItemStackTo(slotStack, PLAYER_SLOTS_START, PLAYER_SLOTS_END, false)) {
				return ItemStack.EMPTY;
			}
		}

		if (slotStack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}

		if (slotStack.getCount() == result.getCount()) {
			return ItemStack.EMPTY;
		}

		slot.onTake(player, slotStack);
		return result;
	}
}
