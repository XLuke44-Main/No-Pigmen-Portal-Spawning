package com.xluke44.nopigmenportal;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(
        modid = NoZombiePigmenFromPortals.MODID,
        name = NoZombiePigmenFromPortals.NAME,
        version = NoZombiePigmenFromPortals.VERSION,
        useMetadata = true,
        acceptableRemoteVersions = "*"
)

public final class NoZombiePigmenFromPortals {

    public static final String MODID = "nopigmenportal";
    public static final String NAME = "No Zombie Pigmen From Nether Portals";
    public static final String VERSION = "1.0.1";

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        // Server side only.
        if (event.getWorld().isRemote) {
            return;
        }

        Entity entity = event.getEntity();

        // Only target vanilla Zombie Pigmen.
        if (!(entity instanceof EntityPigZombie)) {
            return;
        }


        if (!isVanillaPortalSpawn()) {
            return;
        }


        if (!isNearPortal(event)) {
            return;
        }

        event.setCanceled(true);
    }

    private static boolean isVanillaPortalSpawn() {
        StackTraceElement[] stack =
                Thread.currentThread().getStackTrace();

        for (StackTraceElement element : stack) {
            if (!"net.minecraft.block.BlockPortal"
                    .equals(element.getClassName())) {
                continue;
            }

            String method = element.getMethodName();

            if ("updateTick".equals(method)
                    || "func_180650_b".equals(method)) {
                return true;
            }
        }

        return false;
    }

    private static boolean isNearPortal(EntityJoinWorldEvent event) {
        Entity entity = event.getEntity();

        BlockPos center = new BlockPos(
                entity.posX,
                entity.posY,
                entity.posZ
        );

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {

                    BlockPos pos = center.add(dx, dy, dz);

                    Block block = event.getWorld()
                            .getBlockState(pos)
                            .getBlock();

                    if (block == Blocks.PORTAL) {
                        return true;
                    }
                }
            }
        }

        return false;
    }
}
