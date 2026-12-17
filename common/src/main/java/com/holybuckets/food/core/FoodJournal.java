package com.holybuckets.food.core;

import com.holybuckets.foundation.networking.SimpleStringMessage;
import net.minecraft.server.level.ServerPlayer;

public class FoodJournal {

    public static final String MSG_CYCLE = "hbs_food.journal_cycle";

    public static void open(ServerPlayer player) {
        SimpleStringMessage.createAndFire(player, MSG_CYCLE, "cycle");
    }

}
