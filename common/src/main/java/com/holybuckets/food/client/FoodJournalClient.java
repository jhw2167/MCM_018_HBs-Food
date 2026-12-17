package com.holybuckets.food.client;

import com.holybuckets.food.Constants;
import com.holybuckets.food.core.FoodJournal;
import com.holybuckets.food.item.FoodJournalItem;
import com.holybuckets.foundation.client.ClientEventRegistrar;
import com.holybuckets.foundation.client.overlay.ClientOverlayManager;
import com.holybuckets.foundation.client.overlay.OverlayPosition;
import com.holybuckets.foundation.client.overlay.OverlayPriority;
import com.holybuckets.foundation.event.custom.SimpleMessageEvent;
import net.blay09.mods.balm.api.event.client.DisconnectedFromServerEvent;
import net.blay09.mods.balm.api.event.client.GuiDrawEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class FoodJournalClient {

    private static final int MARGIN = 2;
    private static final OverlayPriority PRIORITY = OverlayPriority.SECONDARY;

    private static List<OverlayFoodPage> pages = List.of();
    private static int pageIndex = -1;

    public static void init(ClientEventRegistrar registrar) {
        registrar.registerOnSimpleMessage(FoodJournal.MSG_CYCLE, FoodJournalClient::onCycleMessage);
        registrar.registerOnDisconnectedFromServer(FoodJournalClient::onDisconnected);
        ClientOverlayManager.register(Constants.MOD_ID, PRIORITY, FoodJournalClient::drawOverlay, FoodJournalClient::isOverlayVisible);
    }

    private static void onCycleMessage(SimpleMessageEvent event) {
        Minecraft.getInstance().execute(() -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) return;
            List<OverlayFoodPage> next = inventoryFoods(player.getInventory());
            pageIndex = nextIndex(next);
            pages = next;
        });
    }

    private static List<OverlayFoodPage> inventoryFoods(Inventory inventory) {
        Set<Item> found = new LinkedHashSet<>();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && stack.isEdible()) found.add(stack.getItem());
        }
        List<OverlayFoodPage> next = new ArrayList<>();
        for (Item food : found) next.add(new OverlayFoodPage(food));
        return next;
    }

    private static int nextIndex(List<OverlayFoodPage> next) {
        if (next.isEmpty()) return -1;
        if (pageIndex < 0 || pageIndex >= pages.size()) return 0;
        Item current = pages.get(pageIndex).getFood();
        for (int i = 0; i < next.size(); i++) {
            if (next.get(i).getFood() == current) return (i + 1) % next.size();
        }
        return 0;
    }

    private static void onDisconnected(DisconnectedFromServerEvent event) {
        Minecraft.getInstance().execute(() -> {
            pages = List.of();
            pageIndex = -1;
        });
    }

    private static boolean isOverlayVisible() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) return false;
        return pageIndex >= 0 && pageIndex < pages.size() && isHoldingJournal(player);
    }

    private static void drawOverlay(GuiDrawEvent.Post event, OverlayPosition position) {
        if (!isOverlayVisible()) return;
        Minecraft mc = Minecraft.getInstance();
        OverlayFoodPage page = pages.get(pageIndex);
        int edgeX = position.edgeX(mc.getWindow().getGuiScaledWidth(), MARGIN);
        int y = position.topY(mc.getWindow().getGuiScaledHeight(), page.getHeight(mc.font), MARGIN);
        page.draw(event.getGuiGraphics(), mc.font, edgeX, y, position.isRight());
    }

    private static boolean isHoldingJournal(LocalPlayer player) {
        return player.getMainHandItem().getItem() instanceof FoodJournalItem
            || player.getOffhandItem().getItem() instanceof FoodJournalItem;
    }

}
