package com.holybuckets.food.core;

import com.holybuckets.foundation.event.EventRegistrar;
import com.holybuckets.foundation.event.custom.WakeUpAllPlayersEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;

public class SleepManager {

    private static final int BED_SEARCH_RADIUS = 1;
    private static final float PARTIAL_RESTORE_HEALTH = 20f;

    public static void init(EventRegistrar reg) {
        reg.registerOnWakeUpAllPlayers(SleepManager::onWakeUpPlayers);
    }

    private static void onWakeUpPlayers(WakeUpAllPlayersEvent event) {
        ServerLevel level = event.getLevel();
        for (ServerPlayer player : event.getSleepingPlayers()) {
            float maxHealth = player.getMaxHealth();
            if (isNearBed(level, player.blockPosition())) {
                player.setHealth(maxHealth);
            } else {
                player.setHealth(Math.min(player.getHealth() + PARTIAL_RESTORE_HEALTH, maxHealth));
            }
        }
    }

    private static boolean isNearBed(ServerLevel level, BlockPos center) {
        BlockPos min = center.offset(-BED_SEARCH_RADIUS, -BED_SEARCH_RADIUS, -BED_SEARCH_RADIUS);
        BlockPos max = center.offset(BED_SEARCH_RADIUS, BED_SEARCH_RADIUS, BED_SEARCH_RADIUS);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (level.getBlockState(pos).is(BlockTags.BEDS)) return true;
        }
        return false;
    }
}
