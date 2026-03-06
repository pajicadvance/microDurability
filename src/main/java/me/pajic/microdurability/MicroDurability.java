package me.pajic.microdurability;

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

public class MicroDurability implements ClientModInitializer {

    public static ModConfig CONFIG = ConfigApiJava.registerAndLoadConfig(ModConfig::new, RegisterType.CLIENT);

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, id("durability_warning"), Renderer::renderDurabilityWarning);
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, id("durability_bars"), Renderer::renderDurabilityBars);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("microdurability", path);
    }
}