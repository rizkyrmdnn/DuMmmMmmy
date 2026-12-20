package net.mehvahdjukaar.dummmmmmy.platform;

import net.fabricmc.api.ClientModInitializer;
import net.mehvahdjukaar.dummmmmmy.DummmmmmyClient;

public class DummmmmmyFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        DummmmmmyClient.init();
    }
}
