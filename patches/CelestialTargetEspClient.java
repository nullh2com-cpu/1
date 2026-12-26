package dev.celestial.targetesp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class CelestialTargetEspClient implements ClientModInitializer {
    public static boolean enabled = true;
    public static boolean celestial = true;
    public static float radius = 30.0f;
    public static float speed = 1.0f;
    public static int colorA = 0xFF5B9AFF;
    public static int colorB = 0xFFC45CFF;

    private KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.celestial_target_esp.open",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_RSHIFT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                client.gui.setScreen(new CelestialScreen());
            }
        });

        HudOverlay.register();
    }

    public static boolean hasLivingCrosshairTarget(Minecraft client) {
        return enabled
                && client.player != null
                && client.level != null
                && client.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit
                && hit.getEntity() instanceof net.minecraft.world.entity.LivingEntity
                && client.player.distanceTo(hit.getEntity()) <= 64.0f;
    }

    private static final class CelestialScreen extends Screen {
        protected CelestialScreen() {
            super(Component.literal("CELESTIAL"));
        }

        @Override
        protected void init() {
            int cx = width / 2;
            int top = height / 2 - 66;
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    Component.literal("Target ESP: " + (enabled ? "ON" : "OFF")),
                    button -> {
                        enabled = !enabled;
                        button.setMessage(Component.literal("Target ESP: " + (enabled ? "ON" : "OFF")));
                    }).bounds(cx - 92, top + 28, 184, 20).build());

            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    Component.literal("Celestial: " + (celestial ? "ON" : "OFF")),
                    button -> {
                        celestial = !celestial;
                        button.setMessage(Component.literal("Celestial: " + (celestial ? "ON" : "OFF")));
                    }).bounds(cx - 92, top + 54, 184, 20).build());

            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    Component.literal("Glow size: " + Math.round(radius)),
                    button -> {
                        radius = radius >= 46.0f ? 18.0f : radius + 4.0f;
                        button.setMessage(Component.literal("Glow size: " + Math.round(radius)));
                    }).bounds(cx - 92, top + 80, 184, 20).build());

            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                    Component.literal("Close"),
                    button -> onClose()
            ).bounds(cx - 92, top + 110, 184, 20).build());
        }

        @Override
        public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor graphics,
                                       int mouseX, int mouseY, float partialTick) {
            graphics.fill(0, 0, width, height, 0x99050912);
            int x = width / 2 - 112;
            int y = height / 2 - 88;
            graphics.fill(x, y, x + 224, y + 184, 0xF0111728);
            graphics.fill(x, y, x + 224, y + 2, 0xFF6D8DFF);
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
