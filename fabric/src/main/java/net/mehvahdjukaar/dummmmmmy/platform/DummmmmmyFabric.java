package net.mehvahdjukaar.dummmmmmy.platform;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.mehvahdjukaar.dummmmmmy.Dummmmmmy;

public class DummmmmmyFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Dummmmmmy.init();

        if (FabricLoader.getInstance().isModLoaded("lithium")) {
            Dummmmmmy.LOGGER.warn("Lithium detected. MmmMmmMmmMmm scarecrow mode might not work well due to a lithium bug (the mod doesnt have a way to add goals to new entities)");
        }
    }
}
