package com.chickenchest;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Renders the chicken chest in the world with the geometry and texture layout of
 * the original Blockbench model, while animating the lid like a vanilla chest.
 */
public class ChickenChestRenderer implements BlockEntityRenderer<ChickenChestBlockEntity, ChickenChestRenderer.State> {
	private static final Identifier TEXTURE = ChickenChestMod.id("textures/block/ichest.png");
	private static final RenderType RENDER_TYPE = RenderTypes.entityCutoutCull(TEXTURE);

	private static final float BLOCK_SCALE = 1.0F / 16.0F;

	/** Lid hinge: the back top edge of the base, in block coordinates. */
	private static final float PIVOT_X = 8.0F / 16.0F;
	private static final float PIVOT_Y = 10.0F / 16.0F;
	private static final float PIVOT_Z = 15.0F / 16.0F;

	private static final Direction[] FACES = {
			Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN
	};

	// Element data copied from assets/chicken_chest/models/custom/chickenchestmodel.json.
	// Each box is x1, y1, z1, x2, y2, z2 followed by the UV rectangle of every face
	// in FACES order, in block-model UV space (0..16).
	private static final Box BASE = new Box(1, 0, 1, 15, 10, 15, new float[] {
			3.5F, 8.25F, 7.0F, 10.75F,
			0.0F, 8.25F, 3.5F, 10.75F,
			10.5F, 8.25F, 14.0F, 10.75F,
			7.0F, 8.25F, 10.5F, 10.75F,
			7.0F, 8.25F, 3.5F, 4.75F,
			10.5F, 4.75F, 7.0F, 8.25F
	});

	private static final Box LID = new Box(1, 10, 1, 15, 15, 15, new float[] {
			3.5F, 3.5F, 7.0F, 4.75F,
			0.0F, 3.5F, 3.5F, 4.75F,
			10.5F, 3.5F, 14.0F, 4.75F,
			7.0F, 3.5F, 10.5F, 4.75F,
			7.0F, 3.5F, 3.5F, 0.0F,
			10.5F, 0.0F, 7.0F, 3.5F
	});

	private static final Box KNOB = new Box(6, 9, -1, 10, 11, 1, new float[] {
			0.5F, 0.5F, 1.5F, 1.0F,
			0.0F, 0.5F, 0.5F, 1.0F,
			2.0F, 0.5F, 3.0F, 1.0F,
			1.5F, 0.5F, 2.0F, 1.0F,
			1.5F, 0.5F, 0.5F, 0.0F,
			2.5F, 0.0F, 1.5F, 0.5F
	});

	private static final Box LATCH = new Box(7, 6, 0, 9, 9, 1, new float[] {
			0.5F, 1.25F, 1.0F, 2.0F,
			0.25F, 1.25F, 0.5F, 2.0F,
			1.25F, 1.25F, 1.75F, 2.0F,
			1.0F, 1.25F, 1.25F, 2.0F,
			1.0F, 1.25F, 0.5F, 1.0F,
			1.5F, 1.0F, 1.0F, 1.25F
	});

	public ChickenChestRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(ChickenChestBlockEntity blockEntity, State state, float tickDelta, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, tickDelta, cameraPos, crumblingOverlay);
		state.facing = blockEntity.getBlockState().getValue(ChickenChestBlock.FACING);
		state.open = blockEntity.getLid().getOpen(tickDelta);
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.mulPose(new Matrix4f().rotationAround(
				Axis.YP.rotationDegrees(180.0F - state.facing.toYRot()), 0.5F, 0.0F, 0.5F));

		int light = state.lightCoords;
		int overlay = OverlayTexture.NO_OVERLAY;

		submitBoxes(poseStack, collector, light, overlay, BASE, LATCH);

		// Same cubic easing as the vanilla chest lid.
		float open = 1.0F - (1.0F - state.open) * (1.0F - state.open) * (1.0F - state.open);

		poseStack.pushPose();
		poseStack.mulPose(new Matrix4f().rotationAround(
				Axis.XP.rotationDegrees(open * 90.0F), PIVOT_X, PIVOT_Y, PIVOT_Z));
		submitBoxes(poseStack, collector, light, overlay, LID, KNOB);
		poseStack.popPose();

		poseStack.popPose();
	}

	private static void submitBoxes(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, Box... boxes) {
		collector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, buffer) -> {
			for (Box box : boxes) {
				for (int face = 0; face < FACES.length; face++) {
					addFace(pose, buffer, box, FACES[face], face, light, overlay);
				}
			}
		});
	}

	private static void addFace(PoseStack.Pose pose, VertexConsumer buffer, Box box, Direction direction, int face, int light, int overlay) {
		// Vanilla block-model vertex order and UV assignment for this direction.
		FaceInfo faceInfo = FaceInfo.fromFacing(direction);
		Vector3fc normal = direction.getUnitVec3f();
		CuboidFace.UVs uvs = box.uvs()[face];

		for (int vertex = 0; vertex < 4; vertex++) {
			Vector3f position = faceInfo.getVertexInfo(vertex).select(box.min(), box.max());
			buffer.addVertex(pose, position)
					.setColor(-1)
					.setUv(uvs.getVertexU(vertex) / 16.0F, uvs.getVertexV(vertex) / 16.0F)
					.setLight(light)
					.setOverlay(overlay)
					.setNormal(pose, normal);
		}
	}

	public static class State extends BlockEntityRenderState {
		public Direction facing = Direction.NORTH;
		public float open;
	}

	private record Box(Vector3f min, Vector3f max, CuboidFace.UVs[] uvs) {
		Box(float x1, float y1, float z1, float x2, float y2, float z2, float[] uvs) {
			this(
					new Vector3f(x1, y1, z1).mul(BLOCK_SCALE),
					new Vector3f(x2, y2, z2).mul(BLOCK_SCALE),
					toUvs(uvs)
			);
		}

		private static CuboidFace.UVs[] toUvs(float[] values) {
			CuboidFace.UVs[] result = new CuboidFace.UVs[FACES.length];
			for (int face = 0; face < result.length; face++) {
				int uv = face * 4;
				result[face] = new CuboidFace.UVs(values[uv], values[uv + 1], values[uv + 2], values[uv + 3]);
			}
			return result;
		}
	}
}
