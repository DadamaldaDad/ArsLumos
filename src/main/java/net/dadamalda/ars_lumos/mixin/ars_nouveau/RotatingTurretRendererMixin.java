package net.dadamalda.ars_lumos.mixin.ars_nouveau;

import com.hollingsworth.arsnouveau.client.renderer.tile.ArsGeoBlockRenderer;
import com.hollingsworth.arsnouveau.client.renderer.tile.RotatingTurretRenderer;
import com.hollingsworth.arsnouveau.common.block.tile.RotatingTurretTile;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@Mixin(RotatingTurretRenderer.class)
public class RotatingTurretRendererMixin extends ArsGeoBlockRenderer<RotatingTurretTile> {

    public RotatingTurretRendererMixin(BlockEntityRendererProvider.Context rendererProvider, GeoModel<RotatingTurretTile> modelProvider) {
        super(rendererProvider, modelProvider);
    }

    @Inject(
            method = "<init>",
            at = @At("TAIL")
    )
    private void addGlowLayer(BlockEntityRendererProvider.Context rendererDispatcherIn, CallbackInfo ci) {
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
