package com.codex.douyinmc;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class DouyinScreen extends Screen {
    private static McefBridge activeBrowser;

    private final MinecraftClient client = MinecraftClient.getInstance();
    private McefBridge browser;

    public DouyinScreen(Text title) {
        super(title);
    }

    static McefBridge activeBrowser() {
        return activeBrowser != null && activeBrowser.isAvailable() ? activeBrowser : null;
    }

    @Override
    protected void init() {
        if (browser == null) {
            browser = McefBridge.create(DouyinMcClient.DOUYIN_URL, false);
            activeBrowser = browser;
            if (!browser.isAvailable()) {
                sendActionBar("message.douyin_mc.mcef_missing");
                return;
            }
            browser.resize(width, height);
            browser.runJavaScript(DouyinScripts.installHelpers());
            sendActionBar("message.douyin_mc.browser_ready");
        } else {
            browser.resize(width, height);
        }
    }

    @Override
    public void resize(MinecraftClient client, int width, int height) {
        super.resize(client, width, height);
        if (browser != null) {
            browser.resize(width, height);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        if (browser != null && browser.isAvailable() && browser.render(context, width, height, mouseX, mouseY, delta)) {
            return;
        }
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 16, 0xFFFFFF);
        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.translatable("message.douyin_mc.mcef_missing"),
                width / 2,
                height / 2,
                0xFF5555
        );
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return browser != null && browser.mouseClicked(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return browser != null && browser.mouseReleased(mouseX, mouseY, button) || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        return browser != null && browser.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
                || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (browser != null) {
            if (keyCode == 266) {
                browser.runJavaScript(DouyinScripts.previous());
                return true;
            }
            if (keyCode == 267) {
                browser.runJavaScript(DouyinScripts.next());
                return true;
            }
            if (keyCode == 32) {
                browser.runJavaScript(DouyinScripts.playPause());
                return true;
            }
            if (browser.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        return browser != null && browser.charTyped(chr, modifiers) || super.charTyped(chr, modifiers);
    }

    @Override
    public void close() {
        if (browser != null) {
            if (activeBrowser == browser) {
                activeBrowser = null;
            }
            browser.close();
            browser = null;
        }
        super.close();
    }

    private void sendActionBar(String translationKey) {
        if (client.player != null) {
            client.player.sendMessage(Text.translatable(translationKey), true);
        }
    }
}
