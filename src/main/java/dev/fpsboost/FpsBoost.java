package dev.fpsboost;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ParticleStatus;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class FpsBoost implements ClientModInitializer {
    // While this file exists the boost is on. It holds your old settings.
    private final Path backup = FabricLoader.getInstance().getConfigDir().resolve("fpsboost-backup.properties");

    @Override
    public void onInitializeClient() {
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.fpsboost.toggle", InputConstants.KEY_H, KeyMapping.Category.MISC));

        Culling.active = Files.exists(backup); // stay on after a restart

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Culling.newTick();
            while (toggle.consumeClick()) {
                toggle(client);
            }
        });
    }

    private void toggle(Minecraft client) {
        String message;
        try {
            if (Files.exists(backup)) {
                restore(client.options);
                Files.delete(backup);
                message = "FPS Boost OFF: your settings are back";
            } else {
                save(client.options);
                boost(client.options);
                message = "FPS Boost ON";
            }
            client.options.save();
        } catch (IOException | IllegalArgumentException e) {
            message = "FPS Boost failed: " + e.getMessage();
        }
        Culling.active = Files.exists(backup);
        if (client.player != null) {
            client.player.sendSystemMessage(Component.literal(message));
        }
    }

    private void boost(Options o) {
        // Only ever lower a setting, never raise one.
        o.renderDistance().set(Math.min(o.renderDistance().get(), 8));
        o.simulationDistance().set(Math.min(o.simulationDistance().get(), 5));
        o.entityDistanceScaling().set(Math.min(o.entityDistanceScaling().get(), 0.75));
        o.biomeBlendRadius().set(0);
        o.entityShadows().set(false);
        o.cloudStatus().set(CloudStatus.OFF);
        o.particles().set(ParticleStatus.MINIMAL);
        o.enableVsync().set(false);
        o.framerateLimit().set(260); // 260 = unlimited
    }

    private void save(Options o) throws IOException {
        Properties p = new Properties();
        p.setProperty("render", String.valueOf(o.renderDistance().get()));
        p.setProperty("simulation", String.valueOf(o.simulationDistance().get()));
        p.setProperty("entityDistance", String.valueOf(o.entityDistanceScaling().get()));
        p.setProperty("biomeBlend", String.valueOf(o.biomeBlendRadius().get()));
        p.setProperty("shadows", String.valueOf(o.entityShadows().get()));
        p.setProperty("clouds", o.cloudStatus().get().name());
        p.setProperty("particles", o.particles().get().name());
        p.setProperty("vsync", String.valueOf(o.enableVsync().get()));
        p.setProperty("fpsLimit", String.valueOf(o.framerateLimit().get()));
        try (Writer w = Files.newBufferedWriter(backup)) {
            p.store(w, "Your settings from before FPS Boost");
        }
    }

    private void restore(Options o) throws IOException {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(backup)) {
            p.load(r);
        }
        o.renderDistance().set(Integer.parseInt(p.getProperty("render")));
        o.simulationDistance().set(Integer.parseInt(p.getProperty("simulation")));
        o.entityDistanceScaling().set(Double.parseDouble(p.getProperty("entityDistance")));
        o.biomeBlendRadius().set(Integer.parseInt(p.getProperty("biomeBlend")));
        o.entityShadows().set(Boolean.parseBoolean(p.getProperty("shadows")));
        o.cloudStatus().set(CloudStatus.valueOf(p.getProperty("clouds")));
        o.particles().set(ParticleStatus.valueOf(p.getProperty("particles")));
        o.enableVsync().set(Boolean.parseBoolean(p.getProperty("vsync")));
        o.framerateLimit().set(Integer.parseInt(p.getProperty("fpsLimit")));
    }
}
