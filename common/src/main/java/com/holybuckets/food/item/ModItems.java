package com.holybuckets.food.item;


import com.holybuckets.food.Constants;
import com.holybuckets.food.block.ModBlocks;
import com.holybuckets.foundation.item.FoundationCreativeTab;
import net.blay09.mods.balm.api.DeferredObject;
import net.blay09.mods.balm.api.item.BalmItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ModItems {
    public static DeferredObject<CreativeModeTab> creativeModeTab;
    public static Item emptyBlockItem;
    public static DeferredObject<Item> foodJournal;

    public static void initialize(BalmItems items) {
        foodJournal = items.registerItem(rl -> new FoodJournalItem(items.itemProperties().stacksTo(1)), id("food_journal"), id(Constants.MOD_ID));
        //creativeModeTab = items.registerCreativeModeTab(id(Constants.MOD_ID), () -> new ItemStack(ModBlocks.templateBlock));
        FoundationCreativeTab.register(Constants.MOD_ID, Constants.MOD_NUM, () -> new Item[] { foodJournal.get() });
    }

    private static ResourceLocation id(String name) {
        return new ResourceLocation(Constants.MOD_ID, name);
    }

}
