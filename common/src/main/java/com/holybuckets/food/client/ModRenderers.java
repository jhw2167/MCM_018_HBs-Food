package com.holybuckets.food.client;

import com.holybuckets.food.Constants;
import net.blay09.mods.balm.api.client.rendering.BalmRenderers;
import net.minecraft.resources.ResourceLocation;

public class ModRenderers {

    public static void clientInitialize(BalmRenderers renderers) {
    }

    private static ResourceLocation id(String name) {
        return new ResourceLocation(Constants.MOD_ID, name);
    }

}
