package net.dadamalda.ars_lumos.mixin.ars_nouveau;

import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.hollingsworth.arsnouveau.client.renderer.tile.ArcaneCoreRenderer;
import com.hollingsworth.arsnouveau.client.renderer.tile.ArsGeoBlockRenderer;
import com.hollingsworth.arsnouveau.common.block.tile.ArcaneCoreTile;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.dadamalda.ars_lumos.rendering.GlowingItemRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

@Mixin(ArcaneCoreRenderer.class)
public class ArcaneCoreRendererMixin extends ArsGeoBlockRenderer<ArcaneCoreTile> {

    public ArcaneCoreRendererMixin(BlockEntityRendererProvider.Context rendererProvider, GeoModel<ArcaneCoreTile> modelProvider) {
        super(rendererProvider, modelProvider);
    }

    @Inject(
            method = "<init>(Lnet/minecraft/client/renderer/blockentity/BlockEntityRendererProvider$Context;Lsoftware/bernie/geckolib/model/GeoModel;)V",
            at = @At("TAIL")
    )
    private void addGlowLayer(BlockEntityRendererProvider.Context rendererDispatcherIn, GeoModel modelProvider, CallbackInfo ci) {
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @ModifyReturnValue(
            method = "getISTER",
            at = @At("RETURN")
    )
    private static GenericItemBlockRenderer addGlowLayerISTER(GenericItemBlockRenderer original) {
        return new GlowingItemRenderer(original.getGeoModel());
    }
}
