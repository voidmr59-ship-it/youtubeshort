package com.example.shorts;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static com.example.shorts.ShortsMod.browser;

public class ShortsScreen extends Screen {
    public ShortsScreen() { super(Component.literal("Shorts")); }

    private int viewW() { return height * 3 / 5; }
    private int left() { return (width - viewW()) / 2; }
    private int bx(double x) { return (int) ((x - left()) * minecraft.getWindow().getGuiScale()); }
    private int by(double y) { return (int) (y * minecraft.getWindow().getGuiScale()); }

    @Override
    protected void init() {
        browser.resize(bx(left() + viewW()), by(height));
        browser.setFocus(true);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        ShortsMod.draw(g, left(), 0, viewW(), height);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        browser.sendMousePress(bx(x), by(y), button);
        browser.setFocus(true);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        browser.sendMouseRelease(bx(x), by(y), button);
        return true;
    }

    @Override
    public void mouseMoved(double x, double y) { browser.sendMouseMove(bx(x), by(y)); }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        browser.sendMouseWheel(bx(x), by(y), sy, 0);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256) { onClose(); return true; } // Esc
        browser.sendKeyPress(key, scan, mods);
        return true;
    }

    @Override
    public boolean keyReleased(int key, int scan, int mods) {
        browser.sendKeyRelease(key, scan, mods);
        return true;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        browser.sendKeyTyped(c, mods);
        return true;
    }

    // Closing with the mini player off leaves the page loaded, so pause the video.
    @Override
    public void removed() {
        browser.setFocus(false);
        if (!ShortsMod.hud) browser.executeJavaScript(
            "document.querySelectorAll('video').forEach(v=>v.pause())", browser.getURL(), 0);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
