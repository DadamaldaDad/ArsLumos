package net.dadamalda.ars_lumos.mixin.ars_nouveau;

import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.hollingsworth.arsnouveau.client.renderer.tile.ReducerTurretRenderer;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.dadamalda.ars_lumos.rendering.GlowingItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ReducerTurretRenderer.class)
public class ReducerTurretRendererMixin {
    @ModifyReturnValue(
            method = "getISTER",
            at = @At("RETURN")
    )
    private static GenericItemBlockRenderer addGlowLayerISTER(GenericItemBlockRenderer original) {
        return new GlowingItemRenderer(original.getGeoModel());
    }
}
