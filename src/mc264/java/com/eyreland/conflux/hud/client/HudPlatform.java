package com.eyreland.conflux.hud.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

final class HudPlatform {
    private static final Identifier BUTTON = Identifier.withDefaultNamespace("widget/button");
    static void register() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.parse("conflux-hud:territory"), graphics -> {
            if (!ConfluxHudClient.trading()) HudRenderer.render(new Canvas(graphics));
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!ConfluxHudClient.isTradeScreen(screen)) return;
            ScreenEvents.afterExtract(screen).register((current, graphics) -> {
                if (ConfluxHudClient.trading() && !HudAccess.hidden()) HudRenderer.render(new Canvas(graphics));
            });
            ScreenEvents.remove(screen).register(current -> ConfluxHudClient.clearTrade());
        });
        HudElementRegistry.replaceElement(VanillaHudElements.BOSS_BAR, Lowered::new);
        HudElementRegistry.replaceElement(VanillaHudElements.PLAYER_LIST, Lowered::new);
    }

    /** Draws an element below the notch. */
    private record Lowered(HudElement element) implements HudElement {
        public void update(DeltaTracker delta) { element.update(delta); }
        public void extractRenderState(GuiGraphicsExtractor graphics) {
            graphics.pose().pushMatrix();
            try {
                graphics.pose().translate(0, HudRenderer.height(graphics.guiWidth()));
                element.extractRenderState(graphics);
            } finally {
                graphics.pose().popMatrix();
            }
        }
    }

    private record Canvas(GuiGraphicsExtractor graphics) implements HudCanvas {
        public int width() { return graphics.guiWidth(); }
        public void buttonSlice(int x, int y, int width, int height, int sliceTop, int sliceHeight) {
            graphics.blitSprite(GuiPipeline.TEXTURED, BUTTON, width, height, 0, sliceTop, x, y + sliceTop, width, sliceHeight);
        }
        public void text(String text, int x, int y, int color) { graphics.text(Minecraft.getInstance().font, text, x, y, color); }
        public void clip(int left, int top, int right, int bottom) { graphics.enableScissor(left, top, right, bottom); }
        public void unclip() { graphics.disableScissor(); }
    }
}
