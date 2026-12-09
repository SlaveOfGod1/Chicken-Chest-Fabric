package com.chickenchest;

public class ChickenChestLid {
	private float open;
	private float previousOpen;

	public void tick(boolean openTarget) {
		this.previousOpen = this.open;
		float target = openTarget ? 1.0F : 0.0F;
		this.open += Math.clamp(target - this.open, -0.1F, 0.1F);
	}

	public float getOpen(float tickDelta) {
		return this.previousOpen + (this.open - this.previousOpen) * tickDelta;
	}
}
