package net.dadamalda.ars_lumos.rendering;

import com.hollingsworth.arsnouveau.common.block.BasicSpellTurret;
import com.hollingsworth.arsnouveau.common.block.tile.BasicSpellTurretTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class TurretGlowLayer extends AutoGlowingGeoLayer<BasicSpellTurretTile> {
    public TurretGlowLayer(GeoRenderer<BasicSpellTurretTile> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, BasicSpellTurretTile animatable, BakedGeoModel bakedModel, @Nullable RenderType renderType, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        LogUtils.getLogger().info("rendering");
        BasicSpellTurretTile blockEntity = renderer.getAnimatable();
        if(blockEntity == null) {
            LogUtils.getLogger().info("no block entity");
            super.render(poseStack, animatable, bakedModel, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
            return;
        }
        if(!blockEntity.getBlockState().hasProperty(BasicSpellTurret.FACING)) {
            LogUtils.getLogger().info("no facing");
            super.render(poseStack, animatable, bakedModel, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
            return;
        }
        Direction facing = blockEntity.getBlockState().getValue(BasicSpellTurret.FACING);
        LogUtils.getLogger().info(facing.toString());
        poseStack.pushPose();
        float rotation = switch (facing) {
            case SOUTH -> 180f;
            case WEST -> 90f;
            case EAST -> -90f;
            default -> 0f;
        };
        poseStack.mulPose(new Quaternionf().rotationY((float)Math.toRadians(rotation)));

        if(facing == Direction.UP) {
            poseStack.mulPose(new Quaternionf().rotationX((float)Math.toRadians(90)));
            poseStack.translate(0, -1, 0);
        } else if(facing == Direction.DOWN) {
            poseStack.mulPose(new Quaternionf().rotationX((float)Math.toRadians(-90)));
            poseStack.translate(0, -1, 0);
        }

        super.render(poseStack, animatable, bakedModel, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
