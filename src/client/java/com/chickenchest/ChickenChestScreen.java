package com.chickenchest;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class ChickenChestScreen extends AbstractContainerScreen<ChickenChestMenu> {
	private static final Identifier TEXTURE = ChickenChestMod.id("textures/gui/chicken_chest_gui.png");
	private static final int LABEL_COLOR = -12566464;

	public ChickenChestScreen(ChickenChestMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 176, 186);
		this.inventoryLabelY = 92;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		graphics.fill(0, 0, this.width, this.height, -1072689136);
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		// Both sections are labelled "Inventory", matching the 4-row layout.
		graphics.text(this.font, this.playerInventoryTitle, this.titleLabelX, this.titleLabelY, LABEL_COLOR, false);
		graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, LABEL_COLOR, false);
	}
}
