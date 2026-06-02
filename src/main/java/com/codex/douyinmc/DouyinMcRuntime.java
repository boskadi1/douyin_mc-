package com.codex.douyinmc;

import net.fabricmc.api.ClientModInitializer;

public final class DouyinMcRuntime implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        System.out.println("[Douyin MC] Loaded. The in-game browser build still requires a Fabric Loom build environment.");
    }
}
