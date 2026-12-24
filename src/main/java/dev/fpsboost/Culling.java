package dev.fpsboost;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Decides what not to draw. Lower numbers = more FPS. */
public final class Culling {
    private static final double CLUTTER_RANGE = 16;      // dropped items, XP orbs
    private static final double ENTITY_RANGE = 48;       // mobs and other entities
    private static final double BLOCK_ENTITY_RANGE = 32; // chests, signs, banners...
    private static final int PARTICLES_PER_TICK = 20;

    public static boolean active;
    private static int particles;

    public static void newTick() {
        particles = 0;
    }

    public static boolean hideEntity(Entity e) {
        LocalPlayer me = Minecraft.getInstance().player;
        // Never hide players or very large things such as bosses.
        if (!active || me == null || e instanceof Player || e.getBbWidth() > 3) {
            return false;
        }
        double range = e instanceof ItemEntity || e instanceof ExperienceOrb ? CLUTTER_RANGE : ENTITY_RANGE;
        return e.distanceToSqr(me) > range * range;
    }

    public static boolean hideBlockEntity(BlockEntity be) {
        LocalPlayer me = Minecraft.getInstance().player;
        if (!active || me == null || be instanceof BeaconBlockEntity) {
            return false;
        }
        return be.getBlockPos().distToCenterSqr(me.position()) > BLOCK_ENTITY_RANGE * BLOCK_ENTITY_RANGE;
    }

    public static boolean dropParticle() {
        return active && ++particles > PARTICLES_PER_TICK;
    }
}
