package com.example.shorts;

import com.cinemamod.mcef.MCEF;
import com.cinemamod.mcef.MCEFBrowser;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ShortsMod implements ClientModInitializer {
    static MCEFBrowser browser;
    static boolean hud = false;

    private static KeyMapping key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(
            new KeyMapping(name, InputConstants.Type.KEYSYM, code, "MC Shorts"));
    }

    @Override
    public void onInitializeClient() {
        KeyMapping open = key("Open Shorts", GLFW.GLFW_KEY_Y);
        KeyMapping mini = key("Toggle mini player", GLFW.GLFW_KEY_U);
        KeyMapping next = key("Next Short", GLFW.GLFW_KEY_PAGE_DOWN);
        KeyMapping prev = key("Previous Short", GLFW.GLFW_KEY_PAGE_UP);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) if (ready(mc)) mc.setScreen(new ShortsScreen());
            while (mini.consumeClick()) if (ready(mc)) hud = !hud;
            while (next.consumeClick()) scroll(-1);
            while (prev.consumeClick()) scroll(1);
        });

        HudRenderCallback.EVENT.register((g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!hud || browser == null || mc.screen != null) return;
            int h = g.guiHeight() / 2;
            int w = h * 3 / 5;
            draw(g, g.guiWidth() - w - 8, 8, w, h);
        });
    }

    // Creates the browser once and keeps it, so your place in the feed is saved.
    static boolean ready(Minecraft mc) {
        if (!MCEF.isInitialized()) {
            if (mc.player != null) mc.player.displayClientMessage(
                Component.literal("Browser is still loading, try again shortly"), true);
            return false;
        }
        if (browser == null) {
            browser = MCEF.createBrowser("https://www.youtube.com/shorts", false);
            int h = mc.getWindow().getHeight();
            browser.resize(h * 3 / 5, h);
        }
        return true;
    }

    static void scroll(int direction) {
        if (browser == null) return;
        int h = Minecraft.getInstance().getWindow().getHeight();
        browser.sendMouseWheel(h * 3 / 10, h / 2, direction, 0);
    }

    static void draw(GuiGraphics g, int x, int y, int w, int h) {
        g.flush();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(CoreShaders.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, browser.getRenderer().getTextureID());
        BufferBuilder b = Tesselator.getInstance()
            .begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        var m = g.pose().last().pose();
        b.addVertex(m, x, y + h, 0).setUv(0, 1).setColor(-1);
        b.addVertex(m, x + w, y + h, 0).setUv(1, 1).setColor(-1);
        b.addVertex(m, x + w, y, 0).setUv(1, 0).setColor(-1);
        b.addVertex(m, x, y, 0).setUv(0, 0).setColor(-1);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.setShaderTexture(0, 0);
        RenderSystem.enableDepthTest();
    }
}
