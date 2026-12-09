package com.chickenchest;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class ChickenChestClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(ChickenChestMod.CHICKEN_CHEST_MENU, ChickenChestScreen::new);
        BlockEntityRenderers.register(ChickenChestMod.CHICKEN_CHEST_BLOCK_ENTITY, ChickenChestRenderer::new);
    }
}
