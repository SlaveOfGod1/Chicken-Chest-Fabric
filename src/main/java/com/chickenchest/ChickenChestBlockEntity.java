package com.chickenchest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ChickenChestBlockEntity extends BlockEntity {
	private final ChickenChestLid lid = new ChickenChestLid();

	public ChickenChestBlockEntity(BlockPos pos, BlockState state) {
		super(ChickenChestMod.CHICKEN_CHEST_BLOCK_ENTITY, pos, state);
	}

	public ChickenChestLid getLid() {
		return this.lid;
	}

	public void tick() {
		this.lid.tick(this.getBlockState().getValue(ChickenChestBlock.OPEN));
	}
}
