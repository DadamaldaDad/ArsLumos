package net.dadamalda.ars_lumos.rendering;

import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class GlowingItemRenderer extends GenericItemBlockRenderer {
    public GlowingItemRenderer(GeoModel model) {
        super(model);
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
