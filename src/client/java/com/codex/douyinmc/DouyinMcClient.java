package com.codex.douyinmc;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class DouyinMcClient implements ClientModInitializer {
    static final String MOD_ID = "douyin_mc";
    static final String DOUYIN_URL = "https://www.douyin.com/";

    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

    private KeyBinding openKey;
    private KeyBinding nextKey;
    private KeyBinding previousKey;
    private KeyBinding playPauseKey;
    private KeyBinding reloadKey;

    @Override
    public void onInitializeClient() {
        openKey = register("open", GLFW.GLFW_KEY_R);
        nextKey = register("next", GLFW.GLFW_KEY_PAGE_DOWN);
        previousKey = register("previous", GLFW.GLFW_KEY_PAGE_UP);
        playPauseKey = register("play_pause", GLFW.GLFW_KEY_SPACE);
        reloadKey = register("reload", GLFW.GLFW_KEY_O);

        ClientTickEvents.END_CLIENT_TICK.register(this::tickKeys);
    }

    private static KeyBinding register(String name, int keyCode) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + MOD_ID + "." + name,
                InputUtil.Type.KEYSYM,
                keyCode,
                CATEGORY
        ));
    }

    private void tickKeys(MinecraftClient client) {
        while (openKey.wasPressed()) {
            client.setScreen(new DouyinScreen(Text.translatable("screen.douyin_mc.title")));
        }
        while (nextKey.wasPressed()) {
            runOrWarn(client, DouyinScripts.next());
        }
        while (previousKey.wasPressed()) {
            runOrWarn(client, DouyinScripts.previous());
        }
        while (playPauseKey.wasPressed()) {
            runOrWarn(client, DouyinScripts.playPause());
        }
        while (reloadKey.wasPressed()) {
            if (DouyinScreen.activeBrowser() != null) {
                DouyinScreen.activeBrowser().loadUrl(DOUYIN_URL);
            } else {
                warnUnavailable(client);
            }
        }
    }

    private static void runOrWarn(MinecraftClient client, String script) {
        McefBridge browser = DouyinScreen.activeBrowser();
        if (browser == null) {
            warnUnavailable(client);
            return;
        }
        browser.runJavaScript(script);
    }

    private static void warnUnavailable(MinecraftClient client) {
        if (client.player != null) {
            client.player.sendMessage(Text.translatable("message.douyin_mc.browser_unavailable"), true);
        }
    }
}
