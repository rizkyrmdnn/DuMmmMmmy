package net.mehvahdjukaar.dummmmmmy;

import net.fabricmc.fabric.api.client.particle.v1.ParticleGroupRegistry;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.mehvahdjukaar.dummmmmmy.client.DamageNumberParticle;
import net.mehvahdjukaar.dummmmmmy.client.DamageNumberParticleGroup;
import net.mehvahdjukaar.dummmmmmy.client.HayParticle;
import net.mehvahdjukaar.dummmmmmy.client.TargetDummyModel;
import net.mehvahdjukaar.dummmmmmy.client.TargetDummyRenderer;
import net.mehvahdjukaar.dummmmmmy.configs.ClientConfigs;
import net.mehvahdjukaar.dummmmmmy.network.ModMessages;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.ArmorModelSet;

public class DummmmmmyClient {

    public static void init() {
        ClientConfigs.init();
        ModMessages.initClient();

        ModelLayerRegistry.registerModelLayer(DUMMY_BODY, TargetDummyModel::createBodyLayer);
        ModelLayerRegistry.registerArmorModelLayers(DUMMY_ARMOR, TargetDummyModel::createArmorLayers);

        EntityRendererRegistry.register(Dummmmmmy.TARGET_DUMMY.get(), TargetDummyRenderer::new);

        ParticleGroupRegistry.register(DamageNumberParticle.GROUP, DamageNumberParticleGroup::new);
        ParticleProviderRegistry.getInstance().register(Dummmmmmy.NUMBER_PARTICLE.get(), DamageNumberParticle.Factory::new);
        ParticleProviderRegistry.getInstance().register(Dummmmmmy.HAY_PARTICLE.get(), HayParticle.Factory::new);
    }

    public static void setup() {
    }

    private static ModelLayerLocation loc(String name) {
        return new ModelLayerLocation(Dummmmmmy.res(name), name);
    }

    public static final ModelLayerLocation DUMMY_BODY = loc("dummy");
    public static final ArmorModelSet<ModelLayerLocation> DUMMY_ARMOR = new ArmorModelSet<>(
            loc("dummy_armor_head"), loc("dummy_armor_chest"), loc("dummy_armor_legs"), loc("dummy_armor_feet"));
}
