package com.codex.douyinmc;

import net.minecraft.client.gui.DrawContext;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public final class McefBridge {
    private final Object browser;

    private McefBridge(Object browser) {
        this.browser = browser;
    }

    static McefBridge create(String url, boolean transparent) {
        Object created = invokeStatic("com.cinemamod.mcef.MCEF", "createBrowser",
                new Class<?>[]{String.class, boolean.class}, url, transparent);
        if (created == null) {
            created = invokeStatic("net.montoyo.mcef.MCEF", "createBrowser",
                    new Class<?>[]{String.class, boolean.class}, url, transparent);
        }
        return new McefBridge(created);
    }

    boolean isAvailable() {
        return browser != null;
    }

    void loadUrl(String url) {
        invoke("loadURL", new Class<?>[]{String.class}, url);
        invoke("loadUrl", new Class<?>[]{String.class}, url);
    }

    void resize(int width, int height) {
        invoke("resize", new Class<?>[]{int.class, int.class}, width, height);
        invoke("setSize", new Class<?>[]{int.class, int.class}, width, height);
    }

    boolean render(DrawContext context, int width, int height, int mouseX, int mouseY, float delta) {
        return invoke("render", new Class<?>[]{DrawContext.class, int.class, int.class, float.class}, context, mouseX, mouseY, delta)
                || invoke("draw", new Class<?>[]{DrawContext.class, int.class, int.class, float.class}, context, mouseX, mouseY, delta)
                || invoke("draw", new Class<?>[]{DrawContext.class, int.class, int.class, int.class, int.class}, context, 0, 0, width, height)
                || invoke("draw", new Class<?>[]{int.class, int.class}, 0, 0);
    }

    boolean mouseClicked(double mouseX, double mouseY, int button) {
        return invoke("mouseClicked", new Class<?>[]{double.class, double.class, int.class}, mouseX, mouseY, button)
                || invoke("mouseDown", new Class<?>[]{int.class, int.class, int.class}, (int) mouseX, (int) mouseY, button);
    }

    boolean mouseReleased(double mouseX, double mouseY, int button) {
        return invoke("mouseReleased", new Class<?>[]{double.class, double.class, int.class}, mouseX, mouseY, button)
                || invoke("mouseUp", new Class<?>[]{int.class, int.class, int.class}, (int) mouseX, (int) mouseY, button);
    }

    boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        return invoke("mouseScrolled", new Class<?>[]{double.class, double.class, double.class, double.class}, mouseX, mouseY, horizontalAmount, verticalAmount)
                || invoke("mouseWheel", new Class<?>[]{int.class, int.class, double.class}, (int) mouseX, (int) mouseY, verticalAmount);
    }

    boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return invoke("keyPressed", new Class<?>[]{int.class, int.class, int.class}, keyCode, scanCode, modifiers);
    }

    boolean charTyped(char chr, int modifiers) {
        return invoke("charTyped", new Class<?>[]{char.class, int.class}, chr, modifiers);
    }

    void runJavaScript(String script) {
        invoke("runJavaScript", new Class<?>[]{String.class}, script);
        invoke("executeJavaScript", new Class<?>[]{String.class}, script);
        invoke("executeJavaScript", new Class<?>[]{String.class, String.class, int.class}, script, "douyin_mc", 0);
    }

    void close() {
        invoke("close", new Class<?>[0]);
        invoke("destroy", new Class<?>[0]);
    }

    private boolean invoke(String methodName, Class<?>[] parameterTypes, Object... args) {
        if (browser == null) {
            return false;
        }
        try {
            Method method = browser.getClass().getMethod(methodName, parameterTypes);
            method.invoke(browser, args);
            return true;
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException ignored) {
            return false;
        }
    }

    private static Object invokeStatic(String className, String methodName, Class<?>[] parameterTypes, Object... args) {
        try {
            Class<?> type = Class.forName(className);
            Method method = type.getMethod(methodName, parameterTypes);
            return method.invoke(null, args);
        } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException | InvocationTargetException ignored) {
            return null;
        }
    }
}
