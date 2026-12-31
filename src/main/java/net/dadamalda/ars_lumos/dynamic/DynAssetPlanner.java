package net.dadamalda.ars_lumos.dynamic;

import dev.lukebemish.dynamicassetgenerator.api.PathAwareInputStreamSource;
import dev.lukebemish.dynamicassetgenerator.api.ResourceCache;
import dev.lukebemish.dynamicassetgenerator.api.ResourceGenerationContext;
import dev.lukebemish.dynamicassetgenerator.api.client.AssetResourceCache;
import net.dadamalda.ars_lumos.Ars_lumos;
import net.dadamalda.ars_lumos.Config;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.IoSupplier;
import org.apache.commons.io.IOUtils;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class DynAssetPlanner {
    public static final AssetResourceCache ASSET_CACHE =
            ResourceCache.register(new AssetResourceCache(ResourceLocation.fromNamespaceAndPath(Ars_lumos.MODID, "dynamic")));
    public static final ResourceLocation EMPTY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("dynamic_asset_generator", "textures/empty.png");
    public static final ResourceLocation EMISSIVE_PROPERTIES = ResourceLocation.parse("minecraft:optifine/emissive.properties");

    public static Set<ResourceLocation> ASSETS = new HashSet<>();
    public static Map<ResourceLocation, ResourceLocation> ASSET_MAP = new HashMap<>();
    public static String resourcePack = "default";
    public static String resourcePack2 = "default";

    public static void plan() {
        ASSET_CACHE.planSource(new PathAwareInputStreamSource() {
            @Override
            public @NotNull Set<ResourceLocation> getLocations(ResourceGenerationContext resourceGenerationContext) {
                resourcePack = "default";
                resourcePack2 = "default";
                if(Config.detectResourcePacks) {
                    try {
                        InputStream footprint = Objects.requireNonNull(resourceGenerationContext.getResourceSource().getResource(
                                ResourceLocation.parse("ars_nouveau:textures/block/blue_archwood_log.png")
                        )).get();
                        InputStream loafersFootprint = Objects.requireNonNull(resourceGenerationContext.getResourceSource().getResource(
                                ResourceLocation.fromNamespaceAndPath(Ars_lumos.MODID, "textures/configurable/loafers/footprint.png")
                        )).get();

                        if (IOUtils.contentEquals(footprint, loafersFootprint)) {
                            resourcePack = "loafers";
                            Ars_lumos.LOGGER.info("Ars Loafers detected, if this is wrong, change the config");
                        } else {
                            Ars_lumos.LOGGER.info("Ars Loafers not detected, if this is wrong, change the config");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    try {
                        InputStream footprint = Objects.requireNonNull(resourceGenerationContext.getResourceSource().getResource(
                                ResourceLocation.parse("ars_nouveau:textures/item/ritual_wilden_summon.png")
                        )).get();
                        InputStream refreshFootprint = Objects.requireNonNull(resourceGenerationContext.getResourceSource().getResource(
                                ResourceLocation.fromNamespaceAndPath(Ars_lumos.MODID, "textures/configurable/refresh/footprint.png")
                        )).get();

                        if (IOUtils.contentEquals(footprint, refreshFootprint)) {
                            resourcePack2 = "refresh";
                            Ars_lumos.LOGGER.info("Ars Nouveau Refresh detected, if this is wrong, change the config");
                        } else {
                            Ars_lumos.LOGGER.info("Ars Nouveau Refresh not detected, if this is wrong, change the config");
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    if(Config.useLoafers) resourcePack = "loafers";
                    if(Config.useRefresh) resourcePack2 = "refresh";
                }

                ASSETS.clear();
                ASSETS.add(EMISSIVE_PROPERTIES);
                ASSET_MAP.clear();

                addWealdWalker("cascading", Config.enableCascading);
                addWealdWalker("flourishing", Config.enableFlourishing);
                addWealdWalker("vexing", Config.enableVexing);
                addWealdWalker("blazing", Config.enableBlazing);
                addWealdWalker("flashing", Config.enableFlashing);

                if(!Config.enableAll) return ASSETS;

                if(Config.enableCascading) addArchwood(ResourceLocation.parse("ars_nouveau:blue"), "cascading");
                if(Config.enableFlourishing) addArchwood(ResourceLocation.parse("ars_nouveau:green"), "flourishing");
                if(Config.enableVexing) addArchwood(ResourceLocation.parse("ars_nouveau:purple"), "vexing");
                if(Config.enableBlazing) addArchwood(ResourceLocation.parse("ars_nouveau:red"), "blazing");
                if(Config.enableFlashing) {
                    addArchwood(ResourceLocation.parse("ars_elemental:yellow"), "flashing");
                    addTexture(ResourceLocation.parse("ars_elemental:textures/block/yellow_archwood_log_top_e"),
                            resourcePack, !resourcePack.equals("loafers"));
                }
                if(Config.enableDawning) addArchwood(ResourceLocation.parse("archwood_good:orange"), "dawn", true, false);
                if(Config.enableBlinding) addArchwood(ResourceLocation.parse("archwood_good:white"), "bleak", true, false);

                if(Config.enableArchwood && Config.enableCraftingTable) {
                    addTexture(ResourceLocation.parse("ars_nouveau:textures/block/archwood_crafting_table_east_e"));
                    addTexture(ResourceLocation.parse("ars_nouveau:textures/block/archwood_crafting_table_west_e"));
                    addTexture(ResourceLocation.parse("ars_nouveau:textures/block/archwood_crafting_table_north_e"));
                    addTexture(ResourceLocation.parse("ars_nouveau:textures/block/archwood_crafting_table_south_e"));
                }

                if(Config.enableSourceGems && Config.enableSourceGemItem)
                    addFullyEmissive(ResourceLocation.parse("ars_nouveau:textures/item/source_gem"));
                addTexture(ResourceLocation.parse("ars_nouveau:textures/block/basic_spell_turret_glowmask"),
                        (Config.enableSourceGems && Config.enableSpellTurrets) ? resourcePack : "disabled");
                addTexture(ResourceLocation.parse("ars_nouveau:textures/block/spell_turret_glowmask"),
                        (Config.enableSourceGems && Config.enableSpellTurrets) ? resourcePack : "disabled");
                addTexture(ResourceLocation.parse("ars_nouveau:textures/block/spell_turret_timer_glowmask"),
                        (Config.enableSourceGems && Config.enableSpellTurrets) ? resourcePack : "disabled");

                addTexture(ResourceLocation.parse("ars_nouveau:textures/block/arcane_core_glowmask"),
                        (Config.enableSourceGems && Config.enableArcaneCore) ? resourcePack : "disabled");

                if(Config.enableSourceGems && Config.enablePedestals && Objects.equals(resourcePack, "loafers")) {
                    addTexture(ResourceLocation.parse("ars_nouveau:textures/block/arcane_pedestal_e"), "loafers");
                    addTexture(ResourceLocation.parse("ars_nouveau:textures/block/arcane_platform_e"), "loafers");
                }

                if(Config.enableWarpPortals) addTexture(ResourceLocation.parse("ars_nouveau:textures/block/warp_portal_e"), true);
                if(Config.enableSourceJars) addTexture(
                        ResourceLocation.parse("ars_nouveau:textures/block/mana_still_e"), resourcePack, true);

                if(Config.enableArchwood && Config.enableRitualTablets) {
                    for(ResourceLocation tablet : RitualTablets.RITUAL_TABLETS) {
                        if(resourcePack2.equals("refresh") && RitualTablets.RITUAL_TABLETS_REFRESH.contains(tablet)) {
                            addTexture(tablet, "refresh");
                        } else {
                            addTexture(tablet);
                        }
                    }

                    addTexture(ResourceLocation.parse("ars_additions:textures/item/ritual_chunk_loading_e"), true);
                }

                return ASSETS;
            }

            @Override
            @Nullable
            public IoSupplier<InputStream> get(ResourceLocation resourceLocation, ResourceGenerationContext resourceGenerationContext) {
                if(resourceLocation.equals(EMISSIVE_PROPERTIES)) {
                    return () -> new ByteArrayInputStream("suffix.emissive=_e".getBytes(StandardCharsets.UTF_8));
                } else {
                    return resourceGenerationContext.getResourceSource().getResource(ASSET_MAP.getOrDefault(resourceLocation, EMPTY_TEXTURE));
                }
            }
        });
    }

    private static void addAsset(ResourceLocation output, ResourceLocation input) {
        ASSETS.add(output);
        ASSET_MAP.put(output, input);
    }

    private static void addTexture(ResourceLocation location, String variant, boolean hasMcmeta) {
        if(Config.disabledTextures.contains(location)) return;
        ResourceLocation input = ResourceLocation.fromNamespaceAndPath(Ars_lumos.MODID,
                "textures/configurable/"+variant+"/"+location.getNamespace()+"/"+location.getPath());

        addAsset(ResourceLocation.fromNamespaceAndPath(location.getNamespace(), location.getPath()+".png"),
                ResourceLocation.fromNamespaceAndPath(input.getNamespace(), input.getPath()+".png"));
        if(hasMcmeta) {
            addAsset(ResourceLocation.fromNamespaceAndPath(location.getNamespace(), location.getPath()+".png.mcmeta"),
                    ResourceLocation.fromNamespaceAndPath(input.getNamespace(), input.getPath()+".png.mcmeta"));
        }
    }

    private static void addTexture(ResourceLocation location, String variant) {
        addTexture(location, variant, false);
    }

    private static void addTexture(ResourceLocation location) {
        addTexture(location, "default", false);
    }

    private static void addTexture(ResourceLocation location, boolean hasMcmeta) {
        addTexture(location, "default", hasMcmeta);
    }

    private static void addFullyEmissive(ResourceLocation location, boolean hasMcmeta) {
        if(Config.disabledTextures.contains(location)) return;

        addAsset(ResourceLocation.fromNamespaceAndPath(location.getNamespace(), location.getPath()+"_e.png"),
                ResourceLocation.fromNamespaceAndPath(location.getNamespace(), location.getPath()+".png"));
        if(hasMcmeta) {
            addAsset(ResourceLocation.fromNamespaceAndPath(location.getNamespace(), location.getPath()+"_e.png.mcmeta"),
                    ResourceLocation.fromNamespaceAndPath(location.getNamespace(), location.getPath()+".png.mcmeta"));
        }
    }

    private static void addFullyEmissive(ResourceLocation location) {
        addFullyEmissive(location, false);
    }

    private static void addArchwood(ResourceLocation typeColor, String typeName, boolean hasBark, boolean hasLoafers) {
        if(!Config.enableArchwood) return;

        if(Config.enableLogs) {
            for (String permutation : List.of("", "_1", "_2", "_3")) {
                addTexture(typeColor.withPath("textures/block/" + typeColor.getPath() + "_archwood_log"+permutation+"_e"),
                        hasLoafers ? resourcePack : "default", hasLoafers ? !resourcePack.equals("loafers") : true);
            }
        }

        if(Config.enableBark && hasBark) {
            addTexture(ResourceLocation.fromNamespaceAndPath(
                    "arsdelight", "textures/item/ingredient/"+typeName+"_bark_e"));
        }

        if(Config.enablePlanks) {
            addTexture(typeColor.withPath("textures/block/" + typeColor.getPath() + "_archwood_planks_e"));
        }

        if(Config.enableBarrels) {
            addTexture(typeColor.withPath("textures/block/" + typeColor.getPath() + "_archwood_barrel_side_e"));
        }
    }

    private static void addArchwood(ResourceLocation typeColor, String typeName, boolean hasBark) {
        addArchwood(typeColor, typeName, hasBark, true);
    }

    private static void addArchwood(ResourceLocation typeColor, String typeName) {
        addArchwood(typeColor, typeName, true);
    }

    private static void addWealdWalker(String typeName, boolean typeEnabled) {
        boolean enabled = typeEnabled && Config.enableAll && Config.enableArchwood && Config.enableWealdWalkers;

        addTexture(ResourceLocation.fromNamespaceAndPath(
                "ars_nouveau", "textures/entity/" + typeName + "_weald_walker_glowmask"),
                enabled ? "default" : "disabled");

        addTexture(ResourceLocation.fromNamespaceAndPath(
                        "ars_nouveau", "textures/entity/" + typeName + "_weald_waddler_glowmask"),
                enabled ? "default" : "disabled");
    }
}
